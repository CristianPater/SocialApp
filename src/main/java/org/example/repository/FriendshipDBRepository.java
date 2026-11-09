package org.example.repository;

import org.example.models.Friendship;
import org.example.models.User;
import org.example.service.validator.Validator;

import java.util.Optional;

public class FriendshipDBRepository implements Repository<Integer, Friendship> {

    private final Validator<Friendship> validator;
    private final String url;
    private final String user;
    private final String password;

    public FriendshipDBRepository(Validator<Friendship> validator,
                                  String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Optional<Friendship> findOne(Integer id) {
        throw new UnsupportedOperationException("FriendshipDBRepository.findOne is implemented in lab 4");
    }

    @Override
    public Iterable<Friendship> findAll() {
        throw new UnsupportedOperationException("FriendshipDBRepository.findOne is implemented in lab 4");
    }

    @Override
    public Optional<Friendship> save(Friendship entity) {
        throw new UnsupportedOperationException("FriendshipDBRepository.findOne is implemented in lab 4");
    }

    @Override
    public Optional<Friendship> delete(Integer id) {
        throw new UnsupportedOperationException("FriendshipDBRepository.findOne is implemented in lab 4");
    }
}