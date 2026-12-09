package xyz.ivancea.handsondatabases.tasks;

import java.util.Arrays;
import java.util.List;
import xyz.ivancea.handsondatabases.shared.CliAction;
import xyz.ivancea.handsondatabases.shared.TaskConfig;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;
import xyz.ivancea.handsondatabases.shared.tasks.task00.Task00Operations;
import xyz.ivancea.handsondatabases.solutions.task00.Task00SolutionAdapter;
import xyz.ivancea.handsondatabases.tasks.task00.Task00;

public class Task00Config implements TaskConfig<Task00Operations> {

    @Override
    public int id() {
        return 0;
    }

    @Override
    public String displayName() {
        return "Store and read a single number (worked example)";
    }

    @Override
    public String description() {
        return "This completed task shows how to save an integer to a file and retrieve it even after restarting the application.";
    }

    @Override
    public String learningGoals() {
        return "Basic file reading and writing, and converting between integers and stored data.";
    }

    @Override
    public List<String> tips() {
        return List.of("This is an example hint. To see the completed implementation, open `Task00.java` in `tasks/task00/`.");
    }

    @Override
    public Task00Operations getTask(FileHelper fileHelper) {
        return new Task00(fileHelper);
    }

    @Override
    public Task00Operations getSolution(FileHelper fileHelper) {
        return new Task00SolutionAdapter(fileHelper);
    }

    @Override
    public List<CliAction<Task00Operations>> actions() {
        return Arrays.asList(new CliAction<>("store", "Store a number, passed as --data \"123\"", (data, task) -> {
            if (data == null) {
                throw new IllegalArgumentException("store requires data argument");
            }

            task.store(Integer.parseInt(data));
        }), new CliAction<>("read", "Reads the stored number", (_, task) -> {
            Integer response = task.read();
            if (response == null) {
                System.out.println("No number stored");
            } else {
                System.out.println("Number: " + response);
            }
        }));
    }
}
