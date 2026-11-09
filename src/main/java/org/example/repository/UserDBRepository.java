package org.example.repository;

import org.example.models.User;
import org.example.service.validator.Validator;   // adjust to where your Validator lives

import java.util.Optional;

public class UserDBRepository implements Repository<Integer, User> {

    private final Validator<User> validator;
    private final String url;
    private final String user;
    private final String password;

    public UserDBRepository(Validator<User> validator,
                            String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Optional<User> findOne(Integer id) {
        throw new UnsupportedOperationException("UserDbRepository.findOne is implemented in lab 4");
    }

    @Override
    public Iterable<User> findAll() {
        throw new UnsupportedOperationException("UserDbRepository.findAll is implemented in lab 4");
    }

    @Override
    public Optional<User> save(User entity) {
        throw new UnsupportedOperationException("UserDbRepository.save is implemented in lab 4");
    }

    @Override
    public Optional<User> delete(Integer id) {
        throw new UnsupportedOperationException("UserDbRepository.delete is implemented in lab 4");
    }
}
