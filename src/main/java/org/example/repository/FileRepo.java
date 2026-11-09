package org.example.repository;

import org.example.exceptions.RepositoryException;
import org.example.exceptions.ValidationException;
import org.example.models.Entity;
import org.example.service.validator.Validator;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

public abstract class FileRepo<ID, E extends Entity<ID>>
        extends InMemoryRepo<ID, E> {
    //Manages data from files

    private final String fileName;
    private final Validator<E> validator;

    public FileRepo(String fileName, Validator<E> validator) {
        this.fileName = fileName;
        this.validator = validator;
        loadData();
    }

    protected abstract E lineToEntity(String line);
    protected abstract String entityToLine(E entity);

    /**
     * Finds the entity with the given id.
     * @throws RepositoryException if the entity is not valid, if it already exists, or it cannot read from the file
     */

    private void loadData() {
        Path path = Paths.get(fileName);
        if (Files.notExists(path)) {
            createEmptyFile(path);
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;

                E entity;
                try {
                    entity = lineToEntity(line);
                    validator.validate(entity);
                } catch (RepositoryException | ValidationException e) {
                    throw new RepositoryException(
                            fileName + ", line " + lineNumber + ": " + e.getMessage(), e);
                }
                if (entities.containsKey(entity.getId()))
                    throw new RepositoryException(
                            fileName + ", line " + lineNumber + ": duplicate id " + entity.getId());

                entities.put(entity.getId(), entity);
            }
        } catch (IOException e) {
            throw new RepositoryException("Cannot read " + fileName, e);
        }
    }

    /**
     * Creates an empty file
     *
     * @param path the path of the location of the new file
     * @throws RepositoryException if it could not create the file
     */
    private void createEmptyFile(Path path) {
        try {
            if (path.getParent() != null)
                Files.createDirectories(path.getParent());
            Files.createFile(path);
        } catch (IOException e) {
            throw new RepositoryException("Cannot create " + fileName, e);
        }
    }

    /**
     * Writes the data from the memory to the file
     * @throws RepositoryException if it cannot write in the file
     */
    private void writeData() {
        Path path = Paths.get(fileName);
        try {
            if (path.getParent() != null)
                Files.createDirectories(path.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                for (E entity : entities.values()) {
                    writer.write(entityToLine(entity));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RepositoryException("Cannot write " + fileName, e);
        }
    }

    /**
     * Writes an entity to a file
     *
     * @param entity, the value being saved to a file
     * @return the entity if it's already saved in the file, or an empty optional if it was saved to file
     * @throws RepositoryException if it writedata throws an expection
     */
    @Override
    public Optional<E> save(E entity) {
        Optional<E> result = super.save(entity);
        if (result.isEmpty()) {
            try {
                writeData();
            } catch (RepositoryException e) {
                entities.remove(entity.getId());
                throw e;
            }
        }
        return result;
    }

    /**
     * Deletes the entity with the given id.
     *
     * @param id the id of the entity
     * @return the entity, or an empty Optional if there is none with that id
     * @throws RepositoryException if writedata throws the error
     */
    @Override
    public Optional<E> delete(ID id) {
        Optional<E> result = super.delete(id);
        if (result.isPresent()) {
            try {
                writeData();
            } catch (RepositoryException e) {
                entities.put(id, result.get());
                throw e;
            }
        }
        return result;
    }
}