package xyz.ivancea.handsondatabases.shared.tasks.task01;

import java.util.List;

public interface Task01Operations {
    void store(List<Integer> numbers);

    void append(List<Integer> numbers);

    List<Integer> read();
}
