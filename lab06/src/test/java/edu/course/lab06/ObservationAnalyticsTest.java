package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservationAnalyticsTest {

    private final ObservationAnalytics analytics = new ObservationAnalytics();

    private static Observation observation(
            String id, ObservationStatus status, String source, int featureCount) {
        return new Observation(id, status, source, featureCount);
    }

    @Test
    void emptyListProducesEmptyCollections() {
        List<Observation> empty = List.of();

        assertTrue(analytics.countByStatus(empty).isEmpty());
        assertTrue(analytics.uniqueSources(empty).isEmpty());
        assertTrue(analytics.sortedByFeatureCountAndId(empty).isEmpty());
    }

    @Test
    void singleObservationIsHandledByAllOperations() {
        Observation only = observation("obs-1", ObservationStatus.PROCESSING, "iris", 5);

        assertEquals(Map.of(ObservationStatus.PROCESSING, 1),
                analytics.countByStatus(List.of(only)));
        assertEquals(Set.of("iris"), analytics.uniqueSources(List.of(only)));
        assertEquals(List.of(only), analytics.sortedByFeatureCountAndId(List.of(only)));
    }

    @Test
    void countsObservationsByStatusAndKeepsEnumOrder() {
        List<Observation> input = List.of(
                observation("obs-1", ObservationStatus.READY, "iris", 4),
                observation("obs-2", ObservationStatus.RAW, "wine", 6),
                observation("obs-3", ObservationStatus.READY, "iris", 8),
                observation("obs-4", ObservationStatus.REJECTED, "camera", 3),
                observation("obs-5", ObservationStatus.READY, "wine", 5));

        Map<ObservationStatus, Integer> counts = analytics.countByStatus(input);

        assertEquals(Map.of(
                ObservationStatus.RAW, 1,
                ObservationStatus.READY, 3,
                ObservationStatus.REJECTED, 1), counts);
        assertEquals(
                List.of(ObservationStatus.RAW, ObservationStatus.READY, ObservationStatus.REJECTED),
                List.copyOf(counts.keySet()));
    }

    @Test
    void returnsOnlyUniqueSourcesSortedAlphabetically() {
        List<Observation> input = List.of(
                observation("obs-1", ObservationStatus.READY, "wine", 4),
                observation("obs-2", ObservationStatus.READY, "iris", 6),
                observation("obs-3", ObservationStatus.RAW, "wine", 8),
                observation("obs-4", ObservationStatus.READY, "camera", 3),
                observation("obs-5", ObservationStatus.READY, "iris", 5));

        Set<String> sources = analytics.uniqueSources(input);

        assertEquals(Set.of("camera", "iris", "wine"), sources);
        assertEquals(List.of("camera", "iris", "wine"), List.copyOf(sources));
    }

    @Test
    void sortsByFeatureCountThenById() {
        Observation obs3 = observation("obs-3", ObservationStatus.READY, "iris", 4);
        Observation obs2 = observation("obs-2", ObservationStatus.RAW, "wine", 9);
        Observation obs1 = observation("obs-1", ObservationStatus.READY, "camera", 4);
        Observation obs4 = observation("obs-4", ObservationStatus.READY, "iris", 12);
        Observation obs0 = observation("obs-0", ObservationStatus.READY, "wine", 9);

        List<Observation> sorted = analytics.sortedByFeatureCountAndId(
                List.of(obs3, obs2, obs1, obs4, obs0));

        assertEquals(List.of(obs1, obs3, obs0, obs2, obs4), sorted);
    }

    @Test
    void sortingReturnsNewListAndDoesNotModifyInput() {
        Observation low = observation("obs-2", ObservationStatus.READY, "iris", 2);
        Observation high = observation("obs-1", ObservationStatus.READY, "wine", 10);
        List<Observation> input = new ArrayList<>(List.of(high, low));
        List<Observation> snapshot = List.copyOf(input);

        List<Observation> sorted = analytics.sortedByFeatureCountAndId(input);

        assertEquals(List.of(low, high), sorted);
        assertEquals(snapshot, input);
        assertNotSame(input, sorted);
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> analytics.countByStatus(null));
        assertThrows(NullPointerException.class, () -> analytics.uniqueSources(null));
        assertThrows(NullPointerException.class, () -> analytics.sortedByFeatureCountAndId(null));
    }
}
