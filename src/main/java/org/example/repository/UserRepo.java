package org.example.repository;

import org.example.exceptions.RepositoryException;
import org.example.models.User;
import org.example.service.validator.Validator;

public class UserRepo extends FileRepo<Integer, User> {
    //Repository for Users

    public UserRepo(String fileName, Validator<User> validator) {
        super(fileName, validator);
    }

    @Override
    protected User lineToEntity(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3)
            throw new RepositoryException("Invalid user line: " + line);
        try {
            int id = Integer.parseInt(parts[0].trim());
            return new User(id, parts[1].trim(), parts[2].trim());
        } catch (NumberFormatException e) {
            throw new RepositoryException("Invalid user id in line: " + line, e);
        }
    }

    @Override
    protected String entityToLine(User user) {
        return user.getId() + ";" + user.getName() + ";" + user.getPassword();
    }
}