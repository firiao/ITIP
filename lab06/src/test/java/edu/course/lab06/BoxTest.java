package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void storesAndReplacesString() {
        Box<String> box = new Box<>("первое значение");

        assertEquals("первое значение", box.get());

        box.set("второе значение");

        assertEquals("второе значение", box.get());
    }

    @Test
    void storesAndReplacesInteger() {
        Box<Integer> box = new Box<>(10);

        assertEquals(10, box.get());

        box.set(42);

        assertEquals(42, box.get());
    }

    // Пример строки, которая не скомпилируется (оставлен в комментарии):
    // Box<String> wrong = new Box<>("текст"); wrong.set(42);
    // set ожидает String, а получает int: параметр типа T защищает от такой ошибки.
}
