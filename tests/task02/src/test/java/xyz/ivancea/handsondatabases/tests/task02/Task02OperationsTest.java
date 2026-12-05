package xyz.ivancea.handsondatabases.tests.task02;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;
import xyz.ivancea.handsondatabases.shared.tasks.task02.Task02Operations;
import xyz.ivancea.handsondatabases.solutions.task02.Task02SolutionAdapter;
import xyz.ivancea.handsondatabases.tasks.task02.Task02;
import xyz.ivancea.handsondatabases.tests.shared.TaskOperationsTestCase;

class Task02OperationsTest extends TaskOperationsTestCase<Task02Operations> {

    @Test
    void storesAndReadsIntegersInOrder() {
        var task = task();
        var numbers = List.of(42, -7, 0, 42, Integer.MIN_VALUE, Integer.MAX_VALUE);

        task.store(numbers);

        assertThat(task.read()).containsExactlyElementsOf(numbers);
    }

    @Test
    void returnsEmptyListBeforeAnythingIsStored() {
        assertThat(task().read()).isEmpty();
    }

    @Test
    void storingAShorterListReplacesAllPreviousValues() {
        var task = task();
        task.store(List.of(1, 2, 3));
        assertThat(task.read()).containsExactly(1, 2, 3);

        task.store(List.of(4));
        assertThat(task.read()).containsExactly(4);
    }

    @Test
    void appendsMultipleBatchesInOrder() {
        var task = task();
        task.store(List.of(3, 1));
        assertThat(task.read()).containsExactly(3, 1);

        task.append(List.of(2, 3));
        assertThat(task.read()).containsExactly(3, 1, 2, 3);

        task.append(List.of(0, -1));
        assertThat(task.read()).containsExactly(3, 1, 2, 3, 0, -1);
    }

    @Test
    void appendsBeforeAnythingIsStored() {
        var task = task();
        task.append(List.of(3, 1));

        assertThat(task.read()).containsExactly(3, 1);
    }

    @Test
    void storingAnEmptyListClearsPreviousValues() {
        var task = task();
        task.store(List.of(1, 2));
        assertThat(task.read()).containsExactly(1, 2);

        task.store(List.of());
        assertThat(task.read()).isEmpty();
    }

    @Test
    void storesAnEmptyListBeforeAnythingIsStored() {
        var task = task();
        task.store(List.of());

        assertThat(task.read()).isEmpty();
    }

    @Test
    void appendingAnEmptyListPreservesPreviousValues() {
        var task = task();
        task.store(List.of(2, 1));
        assertThat(task.read()).containsExactly(2, 1);

        task.append(List.of());
        assertThat(task.read()).containsExactly(2, 1);
    }

    @Test
    void appendsAnEmptyListBeforeAnythingIsStored() {
        var task = task();
        task.append(List.of());

        assertThat(task.read()).isEmpty();
    }

    @Test
    void repeatedReadsReturnTheSameValues() {
        var task = task();
        task.store(List.of(2, 1));

        assertThat(task.read()).containsExactly(2, 1);
        assertThat(task.read()).containsExactly(2, 1);
    }

    @Test
    void newInstanceReadsStoredAndAppendedValues() {
        var writer = task();
        writer.store(List.of(2, 1));
        assertThat(writer.read()).containsExactly(2, 1);

        writer.append(List.of(3));
        assertThat(writer.read()).containsExactly(2, 1, 3);

        assertThat(task().read()).containsExactly(2, 1, 3);
    }

    @Override
    protected Task02Operations createTask(FileHelper fileHelper) {
        return new Task02(fileHelper);
    }

    @Override
    protected Task02Operations createSolution(FileHelper fileHelper) {
        return new Task02SolutionAdapter(fileHelper);
    }

    @Override
    protected void doCheckImplementation(Task02Operations implementation) {
        implementation.store(List.of(1));
        implementation.append(List.of(2));
        implementation.read();
    }
}
