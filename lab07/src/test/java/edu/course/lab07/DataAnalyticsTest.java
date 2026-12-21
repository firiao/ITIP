package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private static Observation observation(
            ObservationStatus status, String source, String label, int featureCount) {
        return new Observation(status, source, label, featureCount);
    }

    @Test
    void emptyListProducesEmptyResults() {
        List<Observation> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, ObservationStatus.READY).isEmpty());
        assertTrue(analytics.normalizedLabels(empty).isEmpty());
        assertTrue(analytics.countBySource(empty).isEmpty());
        assertEquals(Optional.empty(), analytics.maxByFeatureCount(empty));
        assertTrue(analytics.sortedBySourceAndFeatureCount(empty).isEmpty());
        assertTrue(analytics.averageFeatureCountBySource(empty).isEmpty());
    }

    @Test
    void singleObservationIsHandledByAllOperations() {
        Observation only = observation(ObservationStatus.READY, "  Iris ", "  Vision  ", 7);
        List<Observation> input = List.of(only);

        assertEquals(List.of(only), analytics.filterByStatus(input, ObservationStatus.READY));
        assertEquals(List.of("vision"), analytics.normalizedLabels(input));
        assertEquals(Map.of("iris", 1L), analytics.countBySource(input));
        assertEquals(Optional.of(only), analytics.maxByFeatureCount(input));
        assertEquals(List.of(only), analytics.sortedBySourceAndFeatureCount(input));
        assertEquals(Map.of("iris", 7.0), analytics.averageFeatureCountBySource(input));
    }

    @Test
    void filterByStatusKeepsOnlyMatchingObservationsInOriginalOrder() {
        Observation firstReady = observation(ObservationStatus.READY, "iris", "a", 4);
        Observation raw = observation(ObservationStatus.RAW, "iris", "b", 5);
        Observation secondReady = observation(ObservationStatus.READY, "wine", "c", 6);
        Observation processing = observation(ObservationStatus.PROCESSING, "wine", "d", 7);
        List<Observation> input = List.of(firstReady, raw, secondReady, processing);

        List<Observation> result = analytics.filterByStatus(input, ObservationStatus.READY);

        assertEquals(List.of(firstReady, secondReady), result);
    }

    @Test
    void filterByStatusReturnsEmptyListWhenStatusIsAbsent() {
        List<Observation> input = List.of(
                observation(ObservationStatus.RAW, "iris", "a", 4),
                observation(ObservationStatus.PROCESSING, "wine", "b", 5));

        assertTrue(analytics.filterByStatus(input, ObservationStatus.REJECTED).isEmpty());
    }

    @Test
    void normalizedLabelsAreTrimmedLowercasedDistinctAndSorted() {
        List<Observation> input = List.of(
                observation(ObservationStatus.READY, "iris", "  Vision  ", 1),
                observation(ObservationStatus.READY, "iris", "NLP", 2),
                observation(ObservationStatus.READY, "iris", "vision", 3),
                observation(ObservationStatus.READY, "iris", "Computer   Vision", 4),
                observation(ObservationStatus.READY, "iris", "Audio", 5));

        List<String> result = analytics.normalizedLabels(input);

        assertEquals(List.of("audio", "computer vision", "nlp", "vision"), result);
    }

    @Test
    void countsObservationsByNormalizedSourceForSeveralGroups() {
        List<Observation> input = List.of(
                observation(ObservationStatus.READY, " Iris ", "a", 1),
                observation(ObservationStatus.RAW, "iris", "b", 2),
                observation(ObservationStatus.READY, "Wine", "c", 3),
                observation(ObservationStatus.REJECTED, "wine", "d", 4),
                observation(ObservationStatus.READY, "camera", "e", 5));

        Map<String, Long> counts = analytics.countBySource(input);

        assertEquals(Map.of("camera", 1L, "iris", 2L, "wine", 2L), counts);
        assertEquals(List.of("camera", "iris", "wine"), List.copyOf(counts.keySet()));
    }

    @Test
    void maxByFeatureCountReturnsObservationWithLargestFeatureCount() {
        Observation small = observation(ObservationStatus.READY, "iris", "a", 4);
        Observation largest = observation(ObservationStatus.RAW, "wine", "b", 15);
        Observation medium = observation(ObservationStatus.READY, "iris", "c", 9);

        Optional<Observation> result = analytics.maxByFeatureCount(List.of(small, largest, medium));

        assertEquals(Optional.of(largest), result);
    }

    @Test
    void maxByFeatureCountReturnsEmptyOptionalForEmptyList() {
        Optional<Observation> result = analytics.maxByFeatureCount(List.of());

        assertTrue(result.isEmpty());
        assertEquals("нет данных", result.map(Observation::label).orElse("нет данных"));
    }

    @Test
    void sortedBySourceAndFeatureCountUsesBothKeys() {
        Observation visionFiveFirst = observation(ObservationStatus.READY, "vision", "first", 5);
        Observation audioThree = observation(ObservationStatus.READY, "audio", "small", 3);
        Observation visionTwelve = observation(ObservationStatus.RAW, " Vision ", "big", 12);
        Observation audioNine = observation(ObservationStatus.READY, "AUDIO", "large", 9);
        Observation visionFiveSecond = observation(ObservationStatus.REJECTED, "vision", "second", 5);
        List<Observation> input =
                List.of(visionFiveFirst, audioThree, visionTwelve, audioNine, visionFiveSecond);

        List<Observation> result = analytics.sortedBySourceAndFeatureCount(input);

        assertEquals(
                List.of(audioNine, audioThree, visionTwelve, visionFiveFirst, visionFiveSecond),
                result);
    }

    @Test
    void analyticsDoesNotModifyInputList() {
        List<Observation> input = new ArrayList<>(List.of(
                observation(ObservationStatus.READY, "wine", "b", 3),
                observation(ObservationStatus.RAW, "iris", "a", 8),
                observation(ObservationStatus.READY, "iris", "c", 5)));
        List<Observation> snapshot = List.copyOf(input);

        List<Observation> filtered = analytics.filterByStatus(input, ObservationStatus.READY);
        List<String> labels = analytics.normalizedLabels(input);
        Map<String, Long> counts = analytics.countBySource(input);
        Optional<Observation> maximum = analytics.maxByFeatureCount(input);
        List<Observation> sorted = analytics.sortedBySourceAndFeatureCount(input);
        Map<String, Double> averages = analytics.averageFeatureCountBySource(input);

        assertEquals(snapshot, input);
        assertNotSame(input, filtered);
        assertNotSame(input, labels);
        assertNotSame(input, counts);
        assertNotSame(input, sorted);
        assertNotSame(input, averages);
        assertTrue(maximum.isPresent());
        assertEquals(snapshot, input);
    }

    @Test
    void averageFeatureCountBySourceComputesAverageInEachGroup() {
        List<Observation> input = List.of(
                observation(ObservationStatus.READY, "iris", "a", 4),
                observation(ObservationStatus.RAW, " Iris ", "b", 8),
                observation(ObservationStatus.READY, "wine", "c", 5),
                observation(ObservationStatus.READY, "wine", "d", 6),
                observation(ObservationStatus.READY, "camera", "e", 10));

        Map<String, Double> averages = analytics.averageFeatureCountBySource(input);

        assertEquals(Map.of("camera", 10.0, "iris", 6.0, "wine", 5.5), averages);
        assertEquals(List.of("camera", "iris", "wine"), List.copyOf(averages.keySet()));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class,
                () -> analytics.filterByStatus(null, ObservationStatus.READY));
        assertThrows(NullPointerException.class,
                () -> analytics.filterByStatus(List.of(), null));
        assertThrows(NullPointerException.class, () -> analytics.normalizedLabels(null));
        assertThrows(NullPointerException.class, () -> analytics.countBySource(null));
        assertThrows(NullPointerException.class, () -> analytics.maxByFeatureCount(null));
        assertThrows(NullPointerException.class, () -> analytics.sortedBySourceAndFeatureCount(null));
        assertThrows(NullPointerException.class, () -> analytics.averageFeatureCountBySource(null));
    }
}
