package xyz.ivancea.handsondatabases.solutions.task02;

import xyz.ivancea.handsondatabases.shared.Task;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class Task02Solution extends Task {
    private static final String FILE_NAME = "numbers.txt";

    public Task02Solution(FileHelper fileHelper) {
        super(fileHelper);
    }

    public void store(List<Integer> numbers) {
        fileHelper.delete(FILE_NAME);

        append(numbers);
    }

    public void append(List<Integer> numbers) {
        if (numbers.isEmpty()) {
            return;
        }

        try (var writer = new OutputStreamWriter(fileHelper.write(FILE_NAME, StandardOpenOption.CREATE, StandardOpenOption.APPEND))) {
            for (var number : numbers) {
                writer.write(String.valueOf(number) + "\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Integer> read() {
        if (!fileHelper.exists(FILE_NAME)) {
            return List.of();
        }

        List<Integer> numbers = new ArrayList<>();

        try (var reader = new InputStreamReader(fileHelper.read(FILE_NAME))) {
            for (var line : reader.readAllLines()) {
                numbers.add(Integer.valueOf(line));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return numbers;
    }
}
