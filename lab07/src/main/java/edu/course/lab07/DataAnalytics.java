package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Аналитика наблюдений на последовательном Stream API.
 *
 * <p>Методы не изменяют входной список, не используют циклы и внешнее изменяемое состояние.
 */
public final class DataAnalytics {

    private static final Comparator<Observation> BY_SOURCE_AND_FEATURE_COUNT =
            Comparator.comparing((Observation observation) -> normalize(observation.source()))
                    .thenComparing(Comparator.comparingInt(Observation::featureCount).reversed());

    /**
     * Отбирает наблюдения с указанным статусом, сохраняя их исходный порядок.
     */
    public List<Observation> filterByStatus(List<Observation> observations, ObservationStatus status) {
        requireList(observations);
        Objects.requireNonNull(status, "status не может быть null");
        return observations.stream()
                .filter(observation -> observation.status() == status)
                .toList();
    }

    /**
     * Возвращает отсортированный список уникальных нормализованных меток.
     */
    public List<String> normalizedLabels(List<Observation> observations) {
        requireList(observations);
        return observations.stream()
                .map(observation -> normalize(observation.label()))
                .filter(label -> !label.isEmpty())
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Считает число наблюдений по каждому нормализованному источнику.
     * Ключи результата отсортированы по алфавиту.
     */
    public Map<String, Long> countBySource(List<Observation> observations) {
        requireList(observations);
        return observations.stream()
                .collect(Collectors.groupingBy(
                        observation -> normalize(observation.source()),
                        TreeMap::new,
                        Collectors.counting()));
    }

    /**
     * Находит наблюдение с максимальным числом признаков.
     * Для пустого списка возвращает пустой {@link Optional}.
     */
    public Optional<Observation> maxByFeatureCount(List<Observation> observations) {
        requireList(observations);
        return observations.stream()
                .max(Comparator.comparingInt(Observation::featureCount));
    }

    /**
     * Сортирует наблюдения по двум ключам: нормализованный источник по возрастанию,
     * затем число признаков по убыванию. При полном равенстве ключей сохраняется
     * исходный порядок элементов.
     */
    public List<Observation> sortedBySourceAndFeatureCount(List<Observation> observations) {
        requireList(observations);
        return observations.stream()
                .sorted(BY_SOURCE_AND_FEATURE_COUNT)
                .toList();
    }

    /**
     * Дополнительная часть: среднее число признаков по каждому нормализованному источнику.
     * Ключи результата отсортированы по алфавиту.
     */
    public Map<String, Double> averageFeatureCountBySource(List<Observation> observations) {
        requireList(observations);
        return observations.stream()
                .collect(Collectors.groupingBy(
                        observation -> normalize(observation.source()),
                        TreeMap::new,
                        Collectors.averagingInt(Observation::featureCount)));
    }

    static String normalize(String text) {
        return text.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private static void requireList(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations не может быть null");
    }
}
