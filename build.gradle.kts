plugins {
    id("java")
    id("application")
    id("com.diffplug.spotless") version "8.2.1"
}

application {
    mainClass.set("xyz.ivancea.handsondatabases.Main")
}

group = "xyz.ivancea"
version = "1.0-SNAPSHOT"

allprojects {
    apply(plugin = "com.diffplug.spotless")
    spotless {
        java {
            target("**/src/main/java/**/*.java", "**/src/test/java/**/*.java")

            eclipse("4.38")
                // From https://github.com/elastic/elasticsearch/blob/004f84a3b7cffa9519ffe18fba90afd6cf868593/build-conventions/formatterConfig.xml
                .configFile("${rootDir}/eclipseFormatterConfig.xml")
            removeUnusedImports()
            trimTrailingWhitespace()
            endWithNewline()
        }
    }

    // Apply test dependencies to all projects (root and subprojects)
    plugins.withType<JavaPlugin> {
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(25))
        }

        dependencies {
            testImplementation(platform("org.junit:junit-bom:5.10.0"))
            testImplementation("org.junit.jupiter:junit-jupiter")
            testImplementation("org.assertj:assertj-core:3.27.7")
            testRuntimeOnly("org.junit.platform:junit-platform-launcher")
        }

        tasks.named<Test>("test") {
            useJUnitPlatform()
        }
    }
}

dependencies {
    implementation(project(":shared"))

    // Make all exercise and solution implementations available to the CLI.
    rootProject.subprojects
        .filter { it.path.startsWith(":tasks:") || it.path.startsWith(":solutions:") }
        .forEach { implementationProject ->
            implementation(project(implementationProject.path))
        }
}

fun registerScaffoldTask(name: String, mode: String, help: String) {
    val taskId = providers.gradleProperty("taskId")
    val title = providers.gradleProperty("title")
    val launcher = javaToolchains.launcherFor(java.toolchain)
    val source = layout.projectDirectory.file("gradle/Scaffold.java").asFile

    tasks.register<JavaExec>(name) {
        group = "development"
        description = help
        javaLauncher.set(launcher)
        mainClass.set(source.absolutePath)
        args(mode, taskId.getOrElse(""), title.getOrElse(""))

        if (mode == "task" && taskId.getOrElse("").isBlank()) {
            notCompatibleWithConfigurationCache("Reads scaffold options from standard input")
            standardInput = System.`in`
        }
    }
}

registerScaffoldTask("scaffoldTask", "task", "Creates an exercise, its operations interface, and CLI configuration.")
registerScaffoldTask("scaffoldSolution", "solution", "Creates a reference solution from the exercise's operations interface.")

tasks.register<JavaExec>("generateTaskDocs") {
    group = "documentation"
    description = "Generates the task index and individual task pages from TasksRegistry."
    mainClass.set("xyz.ivancea.handsondatabases.TaskDocsGenerator")
    classpath = sourceSets.main.get().runtimeClasspath
    args(layout.projectDirectory.dir("docs").asFile.absolutePath)
}
