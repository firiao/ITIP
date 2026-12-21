package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StreamPreparationTest {

    @Test
    void normalizesWordsAndDoesNotModifySourceList() {
        List<String> source = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> before = List.copyOf(source);

        List<String> result = StreamPreparation.normalizeWords(source);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(before, source);
        assertNotSame(source, result);
    }

    @Test
    void skipsBlankWordsAndTrimsSurroundingSpaces() {
        List<String> source = List.of("  b ", " ", "", "aa", "C");

        assertEquals(List.of("B", "C", "AA"), StreamPreparation.normalizeWords(source));
    }

    @Test
    void returnsEmptyListForEmptyInput() {
        assertEquals(List.of(), StreamPreparation.normalizeWords(List.of()));
    }

    @Test
    void rejectsNullList() {
        assertThrows(NullPointerException.class, () -> StreamPreparation.normalizeWords(null));
    }
}
