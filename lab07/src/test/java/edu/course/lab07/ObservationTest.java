package edu.course.lab07;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ObservationTest {

    @Test
    void createsValidObservation() {
        Observation observation = new Observation(ObservationStatus.RAW, " iris ", "  Vision  ", 12);

        assertEquals(ObservationStatus.RAW, observation.status());
        assertEquals(" iris ", observation.source());
        assertEquals("  Vision  ", observation.label());
        assertEquals(12, observation.featureCount());
    }

    @Test
    void rejectsNullAndBlankTextFields() {
        assertThrows(NullPointerException.class,
                () -> new Observation(null, "iris", "vision", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation(ObservationStatus.READY, null, "vision", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation(ObservationStatus.READY, "   ", "vision", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation(ObservationStatus.READY, "iris", null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation(ObservationStatus.READY, "iris", "   ", 1));
    }

    @Test
    void rejectsNonPositiveFeatureCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Observation(ObservationStatus.READY, "iris", "vision", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation(ObservationStatus.READY, "iris", "vision", -3));
    }
}
