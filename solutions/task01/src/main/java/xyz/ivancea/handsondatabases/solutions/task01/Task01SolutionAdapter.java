package xyz.ivancea.handsondatabases.solutions.task01;

import java.util.List;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;
import xyz.ivancea.handsondatabases.shared.tasks.task01.Task01Operations;

/** CLI adapter; follow {@link Task01Solution} only if you want to see the solution. */
public class Task01SolutionAdapter implements Task01Operations {
    private final Task01Solution solution;

    public Task01SolutionAdapter(FileHelper fileHelper) {
        this.solution = new Task01Solution(fileHelper);
    }

    @Override
    public void store(List<Integer> numbers) {
        solution.store(numbers);
    }

    @Override
    public void append(List<Integer> numbers) {
        solution.append(numbers);
    }

    @Override
    public List<Integer> read() {
        return solution.read();
    }
}
