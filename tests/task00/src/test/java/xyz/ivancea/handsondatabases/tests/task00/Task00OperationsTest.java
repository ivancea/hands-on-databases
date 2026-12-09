package xyz.ivancea.handsondatabases.tests.task00;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.ivancea.handsondatabases.shared.helpers.FileHelper;
import xyz.ivancea.handsondatabases.shared.tasks.task00.Task00Operations;
import xyz.ivancea.handsondatabases.solutions.task00.Task00SolutionAdapter;
import xyz.ivancea.handsondatabases.tasks.task00.Task00;
import xyz.ivancea.handsondatabases.tests.shared.TaskOperationsTestCase;

class Task00OperationsTest extends TaskOperationsTestCase<Task00Operations> {

    @ParameterizedTest
    @ValueSource(ints = { 42, 0, -42, Integer.MAX_VALUE, Integer.MIN_VALUE, 1, -1 })
    void storesAndReadsNumber(int number) {
        task().store(number);

        assertThat(task().read()).isEqualTo(number);
    }

    @Test
    void returnsNullWhenFileDoesNotExist() {
        assertThat(task().read()).isNull();
    }

    @Test
    void overwritesPreviousValue() {
        task().store(100);
        task().store(200);

        assertThat(task().read()).isEqualTo(200);
    }

    @Test
    void repeatedReadsReturnSameValue() {
        task().store(123);

        assertThat(task().read()).isEqualTo(123);
        assertThat(task().read()).isEqualTo(123);
        assertThat(task().read()).isEqualTo(123);
    }

    @Test
    void storingSameValueRepeatedlyPreservesIt() {
        task().store(42);
        assertThat(task().read()).isEqualTo(42);

        task().store(42);
        assertThat(task().read()).isEqualTo(42);

        task().store(42);
        assertThat(task().read()).isEqualTo(42);
    }

    @Override
    protected Task00Operations createTask(FileHelper fileHelper) {
        return new Task00(fileHelper);
    }

    @Override
    protected Task00Operations createSolution(FileHelper fileHelper) {
        return new Task00SolutionAdapter(fileHelper);
    }

    @Override
    protected void doCheckImplementation(Task00Operations implementation) {
        implementation.store(42);
        implementation.read();
    }
}
