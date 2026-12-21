package edu.course.lab06;

/**
 * Подготовительная часть: ячейка с параметром типа.
 */
public final class Box<T> {
    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }
}
