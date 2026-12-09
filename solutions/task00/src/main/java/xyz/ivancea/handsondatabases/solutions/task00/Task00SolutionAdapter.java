package xyz.ivancea.handsondatabases.solutions.task00;

import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;
import xyz.ivancea.handsondatabases.shared.tasks.task00.Task00Operations;

/** CLI adapter for {@link Task00Solution}. */
public class Task00SolutionAdapter implements Task00Operations {
    private final Task00Solution solution;

    public Task00SolutionAdapter(FileHelper fileHelper) {
        this(new Task00Solution(fileHelper));
    }

    Task00SolutionAdapter(Task00Solution solution) {
        this.solution = solution;
    }

    @Override
    public void store(int number) {
        solution.store(number);
    }

    @Override
    public Integer read() {
        return solution.read();
    }
}
