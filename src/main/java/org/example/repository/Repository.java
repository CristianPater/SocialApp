package org.example.repository;

import org.example.models.Entity;

import java.util.Optional;

public interface Repository<ID, E extends Entity<ID>> {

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