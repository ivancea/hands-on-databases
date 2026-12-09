# Hands-On Databases

A CLI-based learning project for database concepts.

Learn and practice how databases store and query their data
going through small but focused tasks.

Each task is self-contained and focuses on a specific database concept.
Feel free to copy implementations or code between the tasks as needed.
And don't hesitate to throw away the code and start from scratch when starting a new task.

See the [Task Overview](docs/tasks.md) for the available exercises and what you'll learn.

## Quick Start

### Setup

The recommended IDE is [IntelliJ IDEA](https://www.jetbrains.com/idea/download/).
Open the project and wait for the Gradle import to finish.
For terminal use, `java --version` must report Java 17 or newer.
The Gradle wrapper downloads Gradle, Java 25, and all project dependencies automatically.

### Running the Application

Start with [Task 00, the worked example](docs/task00.md). Its
[completed implementation](tasks/task00/src/main/java/xyz/ivancea/handsondatabases/tasks/task00/Task00.java)
shows how to use `FileHelper`, try operations in the CLI, and run the contract tests
before you tackle an exercise yourself.

Use the provided scripts to run the CLI:

- Linux and macOS: `./run.sh`
- Windows: `.\run.bat`

```sh
# List the available tasks and arguments
./run.sh

# Show the worked example's available actions
./run.sh -t 0

# Store a number using the worked example
./run.sh -t 0 -a store -d "123"

# Read it back
./run.sh -t 0 -a read

# Run the worked example's contract tests
./run.sh --test --task 0

# Try Task 02's reference solution
./run.sh -t 2 -a store -d "1,2,3" --solution

# Test your Task 02 implementation against the task contract
./run.sh --test --task 2
```

Exercise and solution data are kept separately under `data/exercise/taskXX/` and `data/solution/taskXX/`.

## Task Progress

Track your progress as you complete each task:

| Task    | Status                                                                                                                                 | Description                         |
| ------- | -------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------- |
| [Task 00](docs/task00.md) | Worked example | Store and read a single number |
| Task 02 | ![Task02](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/ivancea/hands-on-databases/gh-badges/task02-main.json) | Store and read an array of integers |

### Badge Legend

- ⚪ **Not Implemented** - Task has not been implemented
- 🔴 **Failing** - Tests are failing (implementation incomplete or incorrect)
- 🟢 **Passing** - All tests passing!

> **Note for forked repositories:** After forking, update the badge URLs in this README to point to your repository:
>
> ```
> https://raw.githubusercontent.com/ivancea/hands-on-databases/gh-badges/taskXX-main.json
> ```
>
> Badges will automatically update after your first push triggers the workflow.

### Complete the tasks

Each task is a separate module under `tasks/taskXX/`. To complete a task:

1. Find the task class at `tasks/taskXX/src/main/java/xyz/ivancea/handsondatabases/tasks/taskXX/TaskXX.java`
2. Implement the methods defined by the task's operations interface under `shared/src/main/java/xyz/ivancea/handsondatabases/shared/tasks/taskXX/`
3. Use the provided `FileHelper` to read/write files.
   The task will have full control over the given directory, and no other task will access it.
4. Run the task actions with `./run.sh -t XX -a <action>` and its tests with `./run.sh --test --task XX`.
   Different actions may require different data inputs.

## Solutions

Reference solutions are available in the modules under `solutions/`. Feel free to take a look, but always try to solve the tasks yourself first.

Use `./run.sh -t XX -a <action> --solution` to run an action with its reference implementation.

Existing solutions are just a reference: there are many ways to implement each task.
The important part is to understand the concepts and complexity behind each task and solution.

`./gradlew test` runs each available contract suite against both the exercise and solution implementations.

## Roadmap

See the [Roadmap](docs/roadmap.md) for planned features and tasks.
