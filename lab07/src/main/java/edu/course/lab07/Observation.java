package edu.course.lab07;

import java.util.Objects;

/**
 * Минимальная профильная модель наблюдения для задачи анализа данных.
 *
 * @param status       статус обработки наблюдения
 * @param source       источник наблюдения (категория)
 * @param label        текстовая метка
 * @param featureCount число признаков наблюдения
 */
public record Observation(ObservationStatus status, String source, String label, int featureCount) {

    public Observation {
        Objects.requireNonNull(status, "status не может быть null");
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source не может быть null или пустым");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label не может быть null или пустым");
        }
        if (featureCount <= 0) {
            throw new IllegalArgumentException("featureCount должен быть положительным: " + featureCount);
        }
    }
}
