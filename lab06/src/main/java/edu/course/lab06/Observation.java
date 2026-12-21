package edu.course.lab06;

import java.util.Objects;

/**
 * Минимальная профильная модель наблюдения для аналитики.
 */
public final class Observation {
    private final String id;
    private final ObservationStatus status;
    private final String source;
    private final int featureCount;

    public Observation(String id, ObservationStatus status, String source, int featureCount) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id не может быть null или пустым");
        }
        Objects.requireNonNull(status, "status не может быть null");
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source не может быть null или пустым");
        }
        if (featureCount <= 0) {
            throw new IllegalArgumentException("featureCount должен быть положительным: " + featureCount);
        }
        this.id = id;
        this.status = status;
        this.source = source;
        this.featureCount = featureCount;
    }

    public String getId() {
        return id;
    }

    public ObservationStatus getStatus() {
        return status;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    @Override
    public String toString() {
        return "Observation{id='" + id + "', status=" + status
                + ", source='" + source + "', featureCount=" + featureCount + '}';
    }
}
