import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.ReturnTree;
import com.sun.source.tree.ThrowTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.Trees;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.lang.model.element.Modifier;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;

class Scaffold {
    private static final String BASE_PACKAGE = "xyz.ivancea.handsondatabases";
    private static final Path JAVA_SOURCES = Path.of("src/main/java");
    private static final Path SETTINGS = Path.of("settings.gradle.kts");
    private static final Path REGISTRY = javaFile(Path.of(""), BASE_PACKAGE, "TasksRegistry");
    private static final String FILE_HELPER_IMPORT = "import " + BASE_PACKAGE + ".shared.helpers.FileHelper;";

    public static void main(String[] args) {
        try {
            boolean solution = args[0].equals("solution");
            String id = args[1].strip();
            String title = args[2].strip();
            if (id.isEmpty() && !solution) {
                var ids = includes("tasks").matcher(Files.readString(SETTINGS));
                int next = 1;
                while (ids.find()) {
                    next = Math.max(next, Math.addExact(parseId(ids.group(1)), 1));
                }

                var input = new BufferedReader(new InputStreamReader(System.in));
                id = prompt(input, "Task number [%d]:".formatted(next));
                if (id.isBlank()) {
                    id = Integer.toString(next);
                }
                parseId(id);
                title = prompt(input, "Title (optional): Use a short action phrase, e.g. \"Store and read an array of integers\".");
            }

            var task = new TaskName(parseId(id));
            Path lockFile = Path.of(".gradle/scaffold.lock");
            Files.createDirectories(lockFile.getParent());
            try (var channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var lock = channel.tryLock()) {
                if (lock == null) {
                    throw new IllegalArgumentException("Another scaffold command is running.");
                }
                if (solution) {
                    scaffoldSolution(task);
                } else {
                    scaffoldTask(task, title.isBlank() ? "Task " + task.number() : title);
                }
            }
        } catch (IllegalArgumentException | IOException | ArithmeticException e) {
            System.err.println("Scaffold: " + e.getMessage());
            System.exit(1);
        }
    }

    private static String prompt(BufferedReader input, String message) throws IOException {
        System.out.println(message);
        String answer = input.readLine();
        if (answer == null) {
            throw new IllegalArgumentException("Input ended; nothing was created.");
        }
        return answer.strip();
    }

    private static int parseId(String id) {
        if (!id.matches("[0-9]+")) {
            throw new IllegalArgumentException("Provide a positive task number (for example, -PtaskId=3).");
        }
        try {
            int number = Integer.parseInt(id);
            if (number > 0) {
                return number;
            }
        } catch (NumberFormatException ignored) {
            // Report out-of-range numbers the same way as other invalid IDs.
        }
        throw new IllegalArgumentException("Task number must be between 1 and " + Integer.MAX_VALUE + ".");
    }

    private static void scaffoldTask(TaskName task, String title) throws IOException {
        String settings = Files.readString(SETTINGS);
        requireNewModule(settings, "tasks", task);
        String exercisePackage = BASE_PACKAGE + ".tasks." + task.module();
        String configPackage = BASE_PACKAGE + ".tasks";
        String name = task.className();
        String operations = task.operations();
        String exercise = """
            package %s;

            import %s.shared.Task;
            %s
            import %s.%s;

            public class %s extends Task implements %s {
                public %s(FileHelper fileHelper) {
                    super(fileHelper);
                }

                @Override
                public void test() {
                    throw new UnsupportedOperationException("Not implemented yet");
                }
            }
            """.formatted(exercisePackage, BASE_PACKAGE, FILE_HELPER_IMPORT, task.operationsPackage(), operations, name, operations, name);
        String contract = """
            package %s;

            public interface %s {
                void test();
            }
            """.formatted(task.operationsPackage(), operations);
        String config = """
            package %s;

            import java.util.List;
            import %s.shared.CliAction;
            import %s.shared.TaskConfig;
            %s
            import %s.%s;
            import %s.%s;

            public class %sConfig implements TaskConfig<%s> {
                @Override
                public int id() {
                    return %d;
                }

                @Override
                public String displayName() {
                    return "%s";
                }

                @Override
                public String description() {
                    return "";
                }

                @Override
                public String learningGoals() {
                    return "";
                }

                @Override
                public List<String> tips() {
                    return List.of();
                }

                @Override
                public %s getTask(FileHelper fileHelper) {
                    return new %s(fileHelper);
                }

                @Override
                public %s getSolution(FileHelper fileHelper) {
                    throw new UnsupportedOperationException("Task %d solution is not implemented yet");
                }

                @Override
                public List<CliAction<%s>> actions() {
                    return List.of(new CliAction<>("test", "Run the example operation", (_, task) -> task.test()));
                }
            }
            """.formatted(configPackage, BASE_PACKAGE, BASE_PACKAGE, FILE_HELPER_IMPORT, task.operationsPackage(), operations,
                exercisePackage, name, name, operations, task.id(), escapeJava(title), operations, name, operations, task.id(), operations);

        Path module = Path.of("tasks", task.module());
        var registry = parse(REGISTRY);
        MethodTree getAll = registry.method(registry.type("TasksRegistry"), "getAll", 0);
        if (!(singleStatement(getAll) instanceof ReturnTree result)
            || !(result.getExpression() instanceof MethodInvocationTree list)
            || !list.getMethodSelect().toString().equals("List.of")) {
            throw new IllegalArgumentException("Expected TasksRegistry.getAll() to return List.of(...).");
        }
        int end = registry.end(list) - 1;
        String separator = list.getArguments().isEmpty() ? "" : ", ";
        String newRegistry = registry.withImport(configPackage + "." + name + "Config",
            registry.replace(end, end, separator + "new " + name + "Config()"));

        apply(List.of(
            Edit.create(module.resolve("build.gradle.kts"), "// All common configuration is inherited from tasks/build.gradle.kts\n"),
            Edit.create(task.operationsFile(), registry.matchLineEndings(contract)),
            Edit.create(javaFile(module, exercisePackage, name), registry.matchLineEndings(exercise)),
            Edit.create(task.configFile(), registry.matchLineEndings(config)),
            new Edit(REGISTRY, registry.source(), newRegistry),
            new Edit(SETTINGS, settings, addInclude(settings, "tasks", task))
        ));
        System.out.printf("Created %s with an example test() operation. Replace it in %s, the exercise, and the CLI config when ready.%n",
            task.module(), task.operationsFile());
    }

    private static void scaffoldSolution(TaskName task) throws IOException {
        String settings = Files.readString(SETTINGS);
        if (!hasModule(settings, "tasks", task)) {
            throw new IllegalArgumentException("Exercise " + task.module() + " is not registered.");
        }
        requireNewModule(settings, "solutions", task);

        var contract = parse(task.operationsFile());
        ClassTree operations = contract.type(task.operations());
        if (operations.getKind() != Tree.Kind.INTERFACE
            || !operations.getImplementsClause().isEmpty() || !operations.getTypeParameters().isEmpty()) {
            throw new IllegalArgumentException("Declare the operations directly in a non-generic interface.");
        }
        var methods = operations.getMembers().stream()
            .filter(MethodTree.class::isInstance)
            .map(MethodTree.class::cast)
            .filter(method -> method.getBody() == null && !method.getModifiers().getFlags().contains(Modifier.STATIC))
            .toList();
        if (methods.isEmpty()) {
            throw new IllegalArgumentException("Add method signatures to " + task.operationsFile() + " first.");
        }

        String solutionPackage = BASE_PACKAGE + ".solutions." + task.module();
        String solutionName = task.className() + "Solution";
        String adapterName = solutionName + "Adapter";
        String solution = solutionSource(contract, methods, solutionPackage, solutionName);
        String adapter = adapterSource(task, contract, methods, solutionPackage, solutionName, adapterName);

        var config = parse(task.configFile());
        MethodTree getSolution = config.method(config.type(task.className() + "Config"), "getSolution", 1);
        if (!(singleStatement(getSolution) instanceof ThrowTree thrown)
            || !(thrown.getExpression() instanceof NewClassTree exception)
            || !exception.getIdentifier().toString().equals("UnsupportedOperationException")) {
            throw new IllegalArgumentException("Expected an unimplemented getSolution(...) in " + task.configFile() + ".");
        }
        String newConfig = config.withImport(solutionPackage + "." + adapterName, config.replace(
            config.start(thrown), config.end(thrown),
            "return new " + adapterName + "(" + getSolution.getParameters().getFirst().getName() + ");"));

        Path module = Path.of("solutions", task.module());
        apply(List.of(
            Edit.create(module.resolve("build.gradle.kts"), "dependencies {\n    implementation(project(\":shared\"))\n}\n"),
            Edit.create(javaFile(module, solutionPackage, solutionName), config.matchLineEndings(solution)),
            Edit.create(javaFile(module, solutionPackage, adapterName), config.matchLineEndings(adapter)),
            new Edit(task.configFile(), config.source(), newConfig),
            new Edit(SETTINGS, settings, addInclude(settings, "solutions", task))
        ));
        System.out.printf("Created %s and wired it into --solution.%n", module);
    }

    private static String solutionSource(JavaSource contract, List<MethodTree> methods, String packageName, String name) {
        String stubs = methods.stream()
            .map(method -> """
                public %s {
                    throw new UnsupportedOperationException("Not implemented yet");
                }
                """.formatted(signature(contract, method)).indent(4))
            .collect(Collectors.joining("\n"));
        return """
            package %s;

            %s

            public class %s extends Task {
                public %s(FileHelper fileHelper) {
                    super(fileHelper);
                }

            %s}
            """.formatted(packageName, imports(contract, FILE_HELPER_IMPORT, "import " + BASE_PACKAGE + ".shared.Task;"), name, name, stubs);
    }

    private static String adapterSource(TaskName task, JavaSource contract, List<MethodTree> methods, String packageName, String solution, String adapter) {
        String delegates = methods.stream().map(method -> {
            String arguments = method.getParameters().stream().map(parameter -> parameter.getName().toString()).collect(Collectors.joining(", "));
            String prefix = method.getReturnType().toString().equals("void") ? "" : "return ";
            return """
                @Override
                public %s {
                    %sthis.solution.%s(%s);
                }
                """.formatted(signature(contract, method), prefix, method.getName(), arguments).indent(4);
        }).collect(Collectors.joining("\n"));
        return """
            package %s;

            %s

            /** CLI adapter; follow {@link %s} only if you want to see the solution. */
            public class %s implements %s {
                private final %s solution;

                public %s(FileHelper fileHelper) {
                    this.solution = new %s(fileHelper);
                }

            %s}
            """.formatted(packageName, imports(contract, FILE_HELPER_IMPORT, "import " + task.operationsPackage() + "." + task.operations() + ";"),
                solution, adapter, task.operations(), solution, adapter, solution, delegates);
    }

    private static String signature(JavaSource contract, MethodTree method) {
        String typeParameters = method.getTypeParameters().isEmpty() ? ""
            : "<" + method.getTypeParameters().stream().map(contract::text).collect(Collectors.joining(", ")) + "> ";
        String parameters = method.getParameters().stream().map(contract::text).collect(Collectors.joining(", "));
        String exceptions = method.getThrows().isEmpty() ? ""
            : " throws " + method.getThrows().stream().map(contract::text).collect(Collectors.joining(", "));
        return typeParameters + contract.text(method.getReturnType()) + " " + method.getName() + "(" + parameters + ")" + exceptions;
    }

    private static String imports(JavaSource contract, String... required) {
        var imports = new LinkedHashSet<String>();
        contract.unit().getImports().forEach(tree -> imports.add(tree.toString().strip()));
        imports.addAll(List.of(required));
        return imports.stream().sorted().collect(Collectors.joining("\n"));
    }

    private static String escapeJava(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t");
    }

    private static Pattern includes(String group) {
        return Pattern.compile("(?m)^\\h*include\\(\"" + group + ":task([0-9]+)\"\\)\\h*$");
    }

    private static boolean hasModule(String settings, String group, TaskName task) {
        return includes(group).matcher(settings).results().anyMatch(match -> parseId(match.group(1)) == task.id());
    }

    private static void requireNewModule(String settings, String group, TaskName task) {
        if (hasModule(settings, group, task)) {
            throw new IllegalArgumentException(group + ":" + task.module() + " is already registered.");
        }
    }

    private static String addInclude(String settings, String group, TaskName task) {
        var matches = includes(group).matcher(settings).results().toList();
        int end = matches.isEmpty() ? settings.stripTrailing().length() : matches.getLast().end();
        return settings.substring(0, end) + "\ninclude(\"" + group + ":" + task.module() + "\")" + settings.substring(end);
    }

    private static Path javaFile(Path module, String packageName, String className) {
        return module.resolve(JAVA_SOURCES).resolve(packageName.replace('.', '/')).resolve(className + ".java");
    }

    private static Tree singleStatement(MethodTree method) {
        return method.getBody() != null && method.getBody().getStatements().size() == 1 ? method.getBody().getStatements().getFirst() : null;
    }

    private static JavaSource parse(Path path) throws IOException {
        String source = Files.readString(path);
        var compiler = ToolProvider.getSystemJavaCompiler();
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        try (var files = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            var parser = (JavacTask) compiler.getTask(null, files, diagnostics, List.of("-proc:none"), null, files.getJavaFileObjects(path));
            var unit = parser.parse().iterator().next();
            for (var diagnostic : diagnostics.getDiagnostics()) {
                if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
                    throw new IllegalArgumentException(path + ":" + diagnostic.getLineNumber() + ": " + diagnostic.getMessage(Locale.ROOT));
                }
            }
            return new JavaSource(path, source, unit, Trees.instance(parser).getSourcePositions());
        }
    }

    private static void apply(List<Edit> edits) throws IOException {
        // Check every destination before touching the build or the registry.
        for (Edit edit : edits) {
            if (edit.before() == null && Files.exists(edit.path())) {
                throw new IllegalArgumentException(edit.path() + " already exists.");
            }
            if (edit.before() != null && !edit.before().equals(Files.readString(edit.path()))) {
                throw new IllegalArgumentException(edit.path() + " changed while preparing the scaffold.");
            }
        }

        var written = new ArrayList<Edit>();
        try {
            for (Edit edit : edits) {
                write(edit.path(), edit.after(), edit.before() != null);
                written.add(edit);
            }
        } catch (IOException failure) {
            for (Edit edit : written.reversed()) {
                try {
                    if (edit.before() == null) {
                        Files.delete(edit.path());
                    } else {
                        write(edit.path(), edit.before(), true);
                    }
                } catch (IOException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                    System.err.println("Could not restore " + edit.path() + ": " + rollbackFailure.getMessage());
                }
            }
            throw failure;
        }
    }

    private static void write(Path path, String content, boolean replace) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, ".scaffold-", ".tmp");
        try {
            Files.writeString(temp, content);
            if (replace) {
                try {
                    Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
                }
            } else {
                Files.move(temp, path);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private record Edit(Path path, String before, String after) {
        static Edit create(Path path, String text) {
            return new Edit(path, null, text);
        }
    }

    private record TaskName(int id) {
        String number() {
            return String.format(Locale.ROOT, "%02d", id);
        }

        String module() {
            return "task" + number();
        }

        String className() {
            return "Task" + number();
        }

        String operations() {
            return className() + "Operations";
        }

        String operationsPackage() {
            return BASE_PACKAGE + ".shared.tasks." + module();
        }

        Path operationsFile() {
            return javaFile(Path.of("shared"), operationsPackage(), operations());
        }

        Path configFile() {
            return javaFile(Path.of(""), BASE_PACKAGE + ".tasks", className() + "Config");
        }
    }

    private record JavaSource(Path path, String source, CompilationUnitTree unit, SourcePositions positions) {
        ClassTree type(String name) {
            return unit.getTypeDecls().stream().filter(ClassTree.class::isInstance).map(ClassTree.class::cast)
                .filter(type -> type.getSimpleName().contentEquals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No " + name + " declaration in " + path + "."));
        }

        MethodTree method(ClassTree type, String name, int parameters) {
            return type.getMembers().stream().filter(MethodTree.class::isInstance).map(MethodTree.class::cast)
                .filter(method -> method.getName().contentEquals(name) && method.getParameters().size() == parameters)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("No " + name + " method in " + path + "."));
        }

        int start(Tree tree) {
            return Math.toIntExact(positions.getStartPosition(unit, tree));
        }

        int end(Tree tree) {
            return Math.toIntExact(positions.getEndPosition(unit, tree));
        }

        String text(Tree tree) {
            return source.substring(start(tree), end(tree));
        }

        String replace(int start, int end, String replacement) {
            return source.substring(0, start) + replacement + source.substring(end);
        }

        String matchLineEndings(String text) {
            String normalized = text.replace("\r\n", "\n");
            return source.contains("\r\n") ? normalized.replace("\n", "\r\n") : normalized;
        }

        String withImport(String type, String updated) {
            var imports = unit.getImports();
            if (imports.stream().anyMatch(item -> !item.isStatic() && item.getQualifiedIdentifier().toString().equals(type))) {
                return updated;
            }
            int end = end(imports.isEmpty() ? unit.getPackage() : imports.getLast());
            return updated.substring(0, end) + matchLineEndings("\nimport " + type + ";") + updated.substring(end);
        }
    }
}
