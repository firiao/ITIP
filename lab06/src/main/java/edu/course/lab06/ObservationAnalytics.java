package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Аналитика наблюдений обычными коллекциями и циклами.
 */
public final class ObservationAnalytics {

    /**
     * Считает число наблюдений по статусам. EnumMap обходит ключи в порядке объявления статусов.
     */
    public Map<ObservationStatus, Integer> countByStatus(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations не может быть null");
        Map<ObservationStatus, Integer> counts = new EnumMap<>(ObservationStatus.class);
        for (Observation observation : observations) {
            Objects.requireNonNull(observation, "observation не может быть null");
            counts.merge(observation.getStatus(), 1, Integer::sum);
        }
        return counts;
    }

    /**
     * Возвращает уникальные источники в алфавитном порядке.
     */
    public Set<String> uniqueSources(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations не может быть null");
        Set<String> sources = new TreeSet<>();
        for (Observation observation : observations) {
            Objects.requireNonNull(observation, "observation не может быть null");
            sources.add(observation.getSource());
        }
        return sources;
    }

    /**
     * Возвращает новый список наблюдений, отсортированный по числу признаков,
     * затем по идентификатору. Исходный список не изменяется.
     */
    public List<Observation> sortedByFeatureCountAndId(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations не может быть null");
        List<Observation> sorted = new ArrayList<>(observations);
        sorted.sort(Comparator.comparingInt(Observation::getFeatureCount)
                .thenComparing(Observation::getId));
        return sorted;
    }
}
