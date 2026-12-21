package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryTest {

    @Test
    void storesValuesAndPreservesInsertionOrder() {
        Repository<String, Observation> repository = new Repository<>();
        Observation first = new Observation("obs-1", ObservationStatus.READY, "iris", 4);
        Observation second = new Observation("obs-2", ObservationStatus.RAW, "wine", 7);
        Observation third = new Observation("obs-3", ObservationStatus.READY, "camera", 2);

        repository.put(first.getId(), first);
        repository.put(second.getId(), second);
        repository.put(third.getId(), third);

        assertEquals(3, repository.size());
        assertEquals(List.of("obs-1", "obs-2", "obs-3"), repository.ids());
        assertSame(first, repository.get("obs-1"));
        assertTrue(repository.containsKey("obs-2"));
    }

    @Test
    void replacingExistingKeyKeepsItsPositionAndReturnsPreviousValue() {
        Repository<Integer, String> repository = new Repository<>();
        repository.put(1, "one");
        repository.put(2, "two");
        repository.put(3, "three");

        assertEquals("two", repository.put(2, "TWO"));

        assertEquals(3, repository.size());
        assertEquals(List.of(1, 2, 3), repository.ids());
        assertEquals("TWO", repository.get(2));
    }

    @Test
    void removeDeletesOnlyRequestedEntry() {
        Repository<String, Integer> repository = new Repository<>();
        repository.put("a", 1);
        repository.put("b", 2);

        assertEquals(1, repository.remove("a"));

        assertFalse(repository.containsKey("a"));
        assertNull(repository.get("a"));
        assertNull(repository.remove("a"));
        assertEquals(1, repository.size());
        assertEquals(List.of("b"), repository.ids());
    }

    @Test
    void rejectsNullKeysAndValues() {
        Repository<String, String> repository = new Repository<>();

        assertThrows(NullPointerException.class, () -> repository.put(null, "value"));
        assertThrows(NullPointerException.class, () -> repository.put("key", null));
        assertThrows(NullPointerException.class, () -> repository.get(null));
        assertThrows(NullPointerException.class, () -> repository.remove(null));
        assertThrows(NullPointerException.class, () -> repository.containsKey(null));
    }
}
