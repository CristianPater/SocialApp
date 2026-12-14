package org.example.service;

import org.example.exceptions.ServiceException;
import org.example.misc.FriendPair;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.observer.AbstractObservable;
import org.example.observer.ChangeEvent;
import org.example.repository.Repository;
import org.example.service.validator.Validator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class FriendshipService extends AbstractObservable<ChangeEvent> {

    private final Repository<Integer, User> userRepo;
    private final Repository<Integer, Friendship> friendshipRepo;
    private final Validator<Friendship> validator;

    public FriendshipService(Repository<Integer, User> userRepo,
                             Repository<Integer, Friendship> friendshipRepo,
                             Validator<Friendship> validator) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.validator = validator;
    }

    public Friendship addFriendship(String name1, String name2) {
        int id1 = userIdByName(name1);
        int id2 = userIdByName(name2);
        Friendship friendship = new Friendship(nextId(), id1, id2);
        validator.validate(friendship);               // same name twice = self-friendship
        if (findFriendship(id1, id2).isPresent())
            throw new ServiceException(name1 + " and " + name2 + " are already friends");
        friendshipRepo.save(friendship);
        notifyObservers(ChangeEvent.FRIENDSHIPS_CHANGED);
        return friendship;
    }

    public Friendship removeFriendship(String name1, String name2) {
        int id1 = userIdByName(name1);
        int id2 = userIdByName(name2);
        Friendship f = findFriendship(id1, id2)
                .orElseThrow(() -> new ServiceException(name1 + " and " + name2 + " are not friends"));
        friendshipRepo.delete(f.getId());
        notifyObservers(ChangeEvent.FRIENDSHIPS_CHANGED);
        return f;
    }

    private int userIdByName(String name) {
        for (User u : userRepo.findAll())
            if (u.getName().equalsIgnoreCase(name))
                return u.getId();
        throw new ServiceException("User " + name + " does not exist");
    }

    public List<FriendPair> getFriendPairs() {
        List<FriendPair> pairs = new ArrayList<>();
        for (Friendship f : friendshipRepo.findAll()) {
            Optional<User> first = userRepo.findOne(f.getUserId1());
            Optional<User> second = userRepo.findOne(f.getUserId2());
            if (first.isPresent() && second.isPresent())     // skip dangling friendships
                pairs.add(new FriendPair(first.get().getName(), second.get().getName()));
        }
        return pairs;
    }

    private Optional<Friendship> findFriendship(int id1, int id2) {
        for (Friendship f : friendshipRepo.findAll()) {
            boolean sameOrder = f.getUserId1() == id1 && f.getUserId2() == id2;
            boolean reversed  = f.getUserId1() == id2 && f.getUserId2() == id1;
            if (sameOrder || reversed)
                return Optional.of(f);
        }
        return Optional.empty();
    }

    private int nextId() {
        int max = 0;
        for (Friendship f : friendshipRepo.findAll())
            max = Math.max(max, f.getId());
        return max + 1;
    }

    public List<User> getFriendsPage(int userId, int page, int size) {
        if (page < 0 || size <= 0)
            throw new IllegalArgumentException("page must be >= 0 and size > 0");
        List<User> friends = friendsOf(userId);
        int from = Math.min(page * size, friends.size());
        int to = Math.min(from + size, friends.size());
        return friends.subList(from, to);
    }

    public int getFriendsTotalPages(int userId, int size) {
        if (size <= 0)
            throw new IllegalArgumentException("size must be > 0");
        return Math.max(1, (friendsOf(userId).size() + size - 1) / size);
    }

    private List<User> friendsOf(int userId) {
        List<User> friends = new ArrayList<>();
        for (Friendship f : friendshipRepo.findAll()) {
            int otherId;
            if (f.getUserId1() == userId) otherId = f.getUserId2();
            else if (f.getUserId2() == userId) otherId = f.getUserId1();
            else continue;
            userRepo.findOne(otherId).ifPresent(friends::add);   // skip dangling friendships
        }
        friends.sort(Comparator.comparing(User::getName, String.CASE_INSENSITIVE_ORDER));
        return friends;
    }

    public boolean areFriends(int id1, int id2) {
        return findFriendship(id1, id2).isPresent();
    }
}