package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Подготовительная часть лабораторной: базовый конвейер Stream API.
 */
public final class StreamPreparation {

    private StreamPreparation() {
    }

    /**
     * Удаляет пустые строки, приводит непустые строки к верхнему регистру и сортирует
     * их сначала по длине, затем по алфавиту. Исходный список не изменяется.
     *
     * @param words исходный список строк
     * @return новый список непустых строк в верхнем регистре
     */
    public static List<String> normalizeWords(List<String> words) {
        Objects.requireNonNull(words, "words не может быть null");
        return words.stream()
                .filter(word -> word != null && !word.isBlank())
                .map(word -> word.strip().toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
