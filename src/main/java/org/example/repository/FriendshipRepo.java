package org.example.repository;

import org.example.exceptions.RepositoryException;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.service.validator.Validator;

public class FriendshipRepo extends FileRepo<Integer, Friendship> {
    //Repository for Friendships

    public FriendshipRepo(String fileName, Validator<Friendship> validator) {
        super(fileName, validator);

    }


    /**
     * Converts a line to a Friendship entity
     *
     * @param line the line from the file
     * @return the Friendship
     * @throws RepositoryException if the line is formated in an invalid way
     */
    @Override
    protected Friendship lineToEntity(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3)
            throw new RepositoryException("Invalid friendship line: " + line);
        try {
            return new Friendship(
                    Integer.parseInt(parts[0].trim()),
                    Integer.parseInt(parts[1].trim()),
                    Integer.parseInt(parts[2].trim()));
        } catch (NumberFormatException e) {
            throw new RepositoryException("Invalid number in line: " + line, e);
        }
    }
    /**
     * Finds the entity with the given id.
     *
     * @param f a frienship
     * @return a String representing the friendship in line form
     */
    @Override
    protected String entityToLine(Friendship f) {
        return f.getId() + ";" + f.getUserId1() + ";" + f.getUserId2();
    }
}