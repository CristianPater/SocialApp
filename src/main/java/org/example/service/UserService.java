package org.example.service;

import org.example.exceptions.ServiceException;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.repository.Repository;
import org.example.service.validator.Validator;

import java.util.Optional;

public class UserService {

    private final Repository<Integer, User> userRepo;
    private final Repository<Integer, Friendship> friendshipRepo;
    private final Validator<User> validator;

    public UserService(Repository<Integer, User> userRepo,
                       Repository<Integer, Friendship> friendshipRepo,
                       Validator<User> validator) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.validator = validator;
    }

    public User addUser(String name, String password) {
        User user = new User(nextId(), name, password);
        validator.validate(user);
        if (findByName(name).isPresent())
            throw new ServiceException("A user named " + name + " already exists");
        if (userRepo.save(user).isPresent())
            throw new ServiceException("User id already exists: " + user.getId());
        return user;
    }

    public User removeUser(String name) {
        User user = findByName(name)
                .orElseThrow(() -> new ServiceException("User " + name + " does not exist"));
        for (Friendship f : friendshipRepo.findAll())
            if (f.getUserId1() == user.getId() || f.getUserId2() == user.getId())
                friendshipRepo.delete(f.getId());       // friendships first
        userRepo.delete(user.getId());                  // then the user
        return user;
    }

    private Optional<User> findByName(String name) {
        for (User u : userRepo.findAll())
            if (u.getName().equalsIgnoreCase(name))
                return Optional.of(u);
        return Optional.empty();
    }

    public Iterable<User> getAllUsers() {
        return userRepo.findAll();
    }

    private int nextId() {
        int max = 0;
        for (User u : userRepo.findAll())
            max = Math.max(max, u.getId());
        return max + 1;
    }
}
