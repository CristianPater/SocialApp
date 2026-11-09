package org.example.models;

import java.util.Objects;

public abstract class Entity <T> {

    final T id;

    public Entity(T id) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        this.id = id;
    }

    public T getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entity<?> other = (Entity<?>) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
