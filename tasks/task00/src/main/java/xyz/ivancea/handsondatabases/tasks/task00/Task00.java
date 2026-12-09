package xyz.ivancea.handsondatabases.tasks.task00;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import xyz.ivancea.handsondatabases.shared.Task;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;
import xyz.ivancea.handsondatabases.shared.tasks.task00.Task00Operations;

public class Task00 extends Task implements Task00Operations {
    /**
     * The name of the file we'll use to persist the data.
     * Multiple files/directories can be used, but here we only need one.
     */
    private static final String FILE_NAME = "number.txt";

    /**
     * Every task must have this constructor parameter-passing.
     * After the {@code super(fileHelper);}, you can add your own code too.
     */
    public Task00(FileHelper fileHelper) {
        super(fileHelper);
    }

    /**
     * This is one of the task methods/actions. It must override the {@code TaskXXOperations} parent class method.
     */
    @Override
    public void store(int number) {
        try (var writer = new OutputStreamWriter(fileHelper.write(FILE_NAME))) {
            writer.write(String.valueOf(number));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Integer read() {
        if (!fileHelper.exists(FILE_NAME)) {
            return null;
        }

        try (var reader = new InputStreamReader(fileHelper.read(FILE_NAME))) {
            String string = reader.readAllAsString();
            return Integer.parseInt(string);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
