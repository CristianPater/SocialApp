package org.example.repository;

import org.example.models.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface Repository<ID, E extends Entity<ID>> {


    default Optional<E> update(E entity) {
        throw new UnsupportedOperationException("update is not supported by this repository");
    }

    default List<E> findPage(int page, int size) {
        List<E> all = new ArrayList<>();
        for (E e : findAll()) all.add(e);
        int from = Math.min(page * size, all.size());
        int to = Math.min(from + size, all.size());
        return all.subList(from, to);
    }

    default long count() {
        long n = 0;
        for (E ignored : findAll()) n++;
        return n;
    }

    /**
     * Finds the entity with the given id.
     *
     * @param id the id of the entity
     * @return the entity, or an empty Optional if there is none with that id
     * @throws IllegalArgumentException if id is null
     */
    Optional<E> findOne(ID id);

    /**
     * Returns all entities. The result is a snapshot: changing it does not
     * affect the repository.
     *
     * @return all entities, never null
     */
    Iterable<E> findAll();

    /**
     * Returns all entities that satisfy the given filter.
     *
     * @param filter the condition an entity must satisfy
     * @return the matching entities, never null
     * @throws IllegalArgumentException if filter is null
     */
    default List<E> findAll(Predicate<E> filter) {
        if (filter == null)
            throw new IllegalArgumentException("filter must not be null");
        List<E> result = new ArrayList<>();
        for (E entity : findAll())
            if (filter.test(entity))
                result.add(entity);
        return result;
    }

    /**
     * Saves a new entity.
     *
     * @param entity the entity to save
     * @return an empty Optional if the entity was saved, or the given entity
     *         if an entity with the same id already exists (nothing is saved)
     * @throws IllegalArgumentException if entity is null
     */
    Optional<E> save(E entity);

    /**
     * Deletes the entity with the given id.
     *
     * @param id the id of the entity to delete
     * @return the removed entity, or an empty Optional if there was none
     * @throws IllegalArgumentException if id is null
     */
    Optional<E> delete(ID id);
}