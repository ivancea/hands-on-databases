package xyz.ivancea.handsondatabases.solutions.task00;

import xyz.ivancea.handsondatabases.shared.Task;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class Task00Solution extends Task {
    private static final String FILE_NAME = "number.txt";

    public Task00Solution(FileHelper fileHelper) {
        super(fileHelper);
    }

    public void store(int number) {
        try (var writer = new OutputStreamWriter(fileHelper.write(FILE_NAME))) {
            writer.write(String.valueOf(number));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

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
