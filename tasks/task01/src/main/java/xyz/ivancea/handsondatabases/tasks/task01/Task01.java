package xyz.ivancea.handsondatabases.tasks.task01;

import java.util.List;
import xyz.ivancea.handsondatabases.shared.Task;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;
import xyz.ivancea.handsondatabases.shared.tasks.task01.Task01Operations;

public class Task01 extends Task implements Task01Operations {
    public Task01(FileHelper fileHelper) {
        super(fileHelper);
    }

    @Override
    public void store(List<Integer> numbers) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void append(List<Integer> numbers) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public List<Integer> read() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
