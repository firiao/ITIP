package edu.course.lab08;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatasetStatisticsTest {

    @Test
    void computesSumAndAverage() {
        PartStatistics statistics = DatasetStatistics.summarize(new double[]{1.0, 2.0, 3.0, 4.0});

        assertEquals(10.0, statistics.sum());
        assertEquals(2.5, statistics.average());
    }

    @Test
    void computesStatisticsForSingleValue() {
        PartStatistics statistics = DatasetStatistics.summarize(new double[]{7.5});

        assertEquals(7.5, statistics.sum());
        assertEquals(7.5, statistics.average());
    }

    @Test
    void rejectsNullEmptyAndNonFiniteParts() {
        assertThrows(IllegalArgumentException.class, () -> DatasetStatistics.summarize(null));
        assertThrows(IllegalArgumentException.class, () -> DatasetStatistics.summarize(new double[0]));
        assertThrows(IllegalArgumentException.class,
                () -> DatasetStatistics.summarize(new double[]{1.0, Double.NaN}));
        assertThrows(IllegalArgumentException.class,
                () -> DatasetStatistics.summarize(new double[]{Double.POSITIVE_INFINITY}));
    }

    @Test
    void doesNotModifyInputArray() {
        double[] values = {1.0, 2.0, 3.0};
        double[] snapshot = values.clone();

        DatasetStatistics.summarize(values);

        assertArrayEquals(snapshot, values);
    }
}
