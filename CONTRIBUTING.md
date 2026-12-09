# Contributing

## Code Formatting

This project uses [Spotless](https://github.com/diffplug/spotless) to maintain consistent code formatting.

Before committing your changes, run:

```sh
./gradlew spotlessApply
```

This will automatically format all Java files according to the project's style rules.

## Adding a New Task

Run `./scaffold` (`.\scaffold.bat` on Windows) to create an exercise. Press Enter
to accept the next task number or leave the title blank. A blank title uses
`Task XX` in the CLI; you can change it later in `TaskXXConfig.displayName()`.

You can also specify the options directly:

```sh
./gradlew scaffoldTask -PtaskId=3 -Ptitle="Store and read a key-value pair"
```

The scaffold includes a placeholder `test()` operation in `Task03Operations`,
an exercise stub in `Task03`, and a `test` CLI action in `Task03Config`. You can
generate a solution immediately or replace the example with your own operations first:

```sh
./gradlew scaffoldSolution -PtaskId=3
```

This generates unimplemented solution methods and wires them into `--solution`.
On Windows, use `gradlew.bat` in place of `./gradlew` to run either command directly.

### Task documentation

Edit the title, description, learning goals, actions, and hints in `TaskXXConfig`.
Run `./gradlew generateTaskDocs` and commit the resulting index and task pages
under [`docs/`](docs/tasks.md). CI checks that the committed pages match the
generated output.

### Adding a task manually

To add a new task to the project, follow these steps:

#### 1. Create a New Module

Copy an existing exercise module (e.g., `tasks/task02/`) and rename it to `tasks/taskXX/`.

Don't forget to add the new module to [settings.gradle.kts](settings.gradle.kts), and rename all its files and packages.

#### 2. Create the Task Class

Create the task implementation class with empty methods that the user will implement:

```java
package xyz.ivancea.handsondatabases.tasks.taskXX;

import xyz.ivancea.handsondatabases.shared.Task;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;

public class TaskXX extends Task {
    public TaskXX(FileHelper fileHelper) {
        super(fileHelper);
    }

    public void someAction() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
```

#### 3. Create the CLI Config Class

Create a configuration class in `src/main/java/xyz/ivancea/handsondatabases/tasks/` to define the task's CLI commands.
See [Task00Config.java](src/main/java/xyz/ivancea/handsondatabases/tasks/Task00Config.java) for an example.

#### 4. Register the Task

Add your new task configuration to the `TasksRegistry` class in [TasksRegistry.java](src/main/java/xyz/ivancea/handsondatabases/TasksRegistry.java).

#### 5. Test Your Task

Run your task using the provided scripts:

```sh
./run.sh -t XX -a action-name
```

#### 6. Update Documentation

Fill in the description, learning goals, and hints in the task configuration,
then regenerate the [Task Overview and task pages](docs/tasks.md) as described above.
