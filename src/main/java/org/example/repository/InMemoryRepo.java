package org.example.repository;

import org.example.models.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryRepo<ID, E extends Entity<ID>>
        implements Repository<ID, E> {
    //Implements the repository interface

    protected final Map<ID, E> entities = new HashMap<>();

    /**
     * Finds the entity with the given id.
     *
     * @param id the id of the entity
     * @return the entity, or an empty Optional if there is none with that id
     * @throws IllegalArgumentException if id is null
     */
    @Override
    public Optional<E> findOne(ID id) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        return Optional.ofNullable(entities.get(id));
    }


    /**
     * Returns an ArrayList of all the values kept in the HashMap
     *
     * @return an array of all entities
     */
    @Override
    public Iterable<E> findAll() {
        return new ArrayList<>(entities.values());
    }

    /**
     * Adds a new entity to the map
     *
     * @param entity the value to be added
     * @return the entity if it already exists in the map, or empty if it doesnt
     * @throws IllegalArgumentException if id is null
     */
    @Override
    public Optional<E> save(E entity) {
        if (entity == null)
            throw new IllegalArgumentException("entity must not be null");
        if (entities.containsKey(entity.getId()))
            return Optional.of(entity);
        entities.put(entity.getId(), entity);
        return Optional.empty();
    }

    /**
     * Deletes the entity with the given id.
     *
     * @param id the id of the entity
     * @return the entity, or an empty Optional if there is none with that id
     * @throws IllegalArgumentException if id is null
     */
    @Override
    public Optional<E> delete(ID id) {
        if (id == null)
            throw new IllegalArgumentException("id must not be null");
        return Optional.ofNullable(entities.remove(id));
    }
}