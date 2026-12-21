package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushPeekAndPopFollowLifoOrder() {
        Stack<String> stack = new Stack<>();

        stack.push("first");
        stack.push("second");
        stack.push("third");

        assertEquals(3, stack.size());
        assertFalse(stack.isEmpty());
        assertEquals("third", stack.peek());
        assertEquals(3, stack.size());
        assertEquals("third", stack.pop());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void worksWithDifferentElementTypes() {
        Stack<Integer> numbers = new Stack<>();
        numbers.push(1);
        numbers.push(2);
        assertEquals(2, numbers.pop());
        assertEquals(1, numbers.pop());

        Stack<Observation> observations = new Stack<>();
        Observation observation =
                new Observation("obs-1", ObservationStatus.READY, "iris", 4);
        observations.push(observation);
        assertEquals(observation, observations.peek());
        assertEquals(observation, observations.pop());
    }

    @Test
    void popAndPeekOnEmptyStackThrowNoSuchElementException() {
        Stack<String> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, stack::pop);
        assertThrows(NoSuchElementException.class, stack::peek);
    }

    @Test
    void nullIsRejectedAndDoesNotChangeStack() {
        Stack<String> stack = new Stack<>();
        stack.push("значение");

        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertEquals(1, stack.size());
        assertEquals("значение", stack.peek());
    }

    @Test
    void stackCanBeReusedAfterBecomingEmpty() {
        Stack<Integer> stack = new Stack<>();
        stack.push(1);
        assertEquals(1, stack.pop());
        assertTrue(stack.isEmpty());

        assertThrows(NoSuchElementException.class, stack::peek);

        stack.push(2);
        assertEquals(2, stack.peek());
        assertEquals(2, stack.pop());
        assertTrue(stack.isEmpty());
    }
}
