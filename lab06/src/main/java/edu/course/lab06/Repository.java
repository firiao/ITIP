package edu.course.lab06;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Дополнительная часть: типизированное хранилище на LinkedHashMap,
 * сохраняющее порядок добавления ключей.
 */
public final class Repository<ID, T> {
    private final Map<ID, T> storage = new LinkedHashMap<>();

    public T put(ID id, T value) {
        Objects.requireNonNull(id, "id не может быть null");
        Objects.requireNonNull(value, "value не может быть null");
        return storage.put(id, value);
    }

    public T get(ID id) {
        Objects.requireNonNull(id, "id не может быть null");
        return storage.get(id);
    }

    public T remove(ID id) {
        Objects.requireNonNull(id, "id не может быть null");
        return storage.remove(id);
    }

    public boolean containsKey(ID id) {
        Objects.requireNonNull(id, "id не может быть null");
        return storage.containsKey(id);
    }

    public int size() {
        return storage.size();
    }

    public List<ID> ids() {
        return List.copyOf(storage.keySet());
    }
}
