package org.example.service;

import org.example.exceptions.ServiceException;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.observer.AbstractObservable;
import org.example.observer.ChangeEvent;
import org.example.repository.Repository;
import org.example.service.validator.Validator;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class UserService extends AbstractObservable<ChangeEvent> {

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
        notifyObservers(ChangeEvent.USERS_CHANGED);
        return user;
    }

    public User removeUser(String name) {
        User user = findByName(name)
                .orElseThrow(() -> new ServiceException("User " + name + " does not exist"));
        for (Friendship f : friendshipRepo.findAll())
            if (f.getUserId1() == user.getId() || f.getUserId2() == user.getId())
                friendshipRepo.delete(f.getId());       // friendships first
        userRepo.delete(user.getId());                  // then the user
        notifyObservers(ChangeEvent.USERS_CHANGED);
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

    public List<User> searchByName(String text) {
        return userRepo.findAll(UserCriteria.nameContains(text));
    }

    public List<User> usersWithoutFriends() {
        return userRepo.findAll(UserCriteria.withoutFriends(friendshipRepo.findAll()));
    }

    public List<User> searchByNameWithFriends(String text) {
        Predicate<User> noFriends = UserCriteria.withoutFriends(friendshipRepo.findAll());
        return userRepo.findAll(
                UserCriteria.nameContains(text).and(Predicate.not(noFriends)));
    }

    public User updateUser(int id, String name, String password) {
        userRepo.findOne(id)
                .orElseThrow(() -> new ServiceException("User " + id + " does not exist"));
        User updated = new User(id, name, password);
        validator.validate(updated);
        findByName(name).ifPresent(other -> {
            if (other.getId() != id)
                throw new ServiceException("A user named " + name + " already exists");
        });
        if (userRepo.update(updated).isPresent())
            throw new ServiceException("User " + id + " does not exist");
        notifyObservers(ChangeEvent.USERS_CHANGED);
        return updated;
    }

    public List<User> getUsersPage(int page, int size) {
        if (page < 0 || size <= 0)
            throw new IllegalArgumentException("page must be >= 0 and size > 0");
        return userRepo.findPage(page, size);
    }

    public int getTotalPages(int size) {
        if (size <= 0)
            throw new IllegalArgumentException("size must be > 0");
        long count = userRepo.count();
        return (int) Math.max(1, (count + size - 1) / size);
    }
}
