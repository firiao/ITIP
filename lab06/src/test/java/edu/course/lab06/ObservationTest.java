package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ObservationTest {

    @Test
    void createsValidObservation() {
        Observation observation =
                new Observation("obs-1", ObservationStatus.RAW, "iris", 12);

        assertEquals("obs-1", observation.getId());
        assertEquals(ObservationStatus.RAW, observation.getStatus());
        assertEquals("iris", observation.getSource());
        assertEquals(12, observation.getFeatureCount());
    }

    @Test
    void rejectsInvalidTextFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new Observation(null, ObservationStatus.READY, "iris", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation("  ", ObservationStatus.READY, "iris", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation("obs-1", ObservationStatus.READY, null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation("obs-1", ObservationStatus.READY, "  ", 1));
    }

    @Test
    void rejectsNullStatusAndNonPositiveFeatureCount() {
        assertThrows(NullPointerException.class,
                () -> new Observation("obs-1", null, "iris", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation("obs-1", ObservationStatus.READY, "iris", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation("obs-1", ObservationStatus.READY, "iris", -2));
    }
}
