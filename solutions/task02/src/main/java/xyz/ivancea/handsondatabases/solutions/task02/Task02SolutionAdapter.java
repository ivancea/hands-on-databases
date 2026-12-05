package xyz.ivancea.handsondatabases.solutions.task02;

import java.util.List;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;
import xyz.ivancea.handsondatabases.shared.tasks.task02.Task02Operations;

/** CLI adapter; follow {@link Task02Solution} only if you want to see the solution. */
public class Task02SolutionAdapter implements Task02Operations {
    private final Task02Solution solution;

    public Task02SolutionAdapter(FileHelper fileHelper) {
        this.solution = new Task02Solution(fileHelper);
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
