package org.example.service;

import org.example.exceptions.ServiceException;
import org.example.misc.FriendPair;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.repository.Repository;
import org.example.service.validator.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FriendshipService {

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
        return friendship;
    }

    public Friendship removeFriendship(String name1, String name2) {
        int id1 = userIdByName(name1);
        int id2 = userIdByName(name2);
        Friendship f = findFriendship(id1, id2)
                .orElseThrow(() -> new ServiceException(name1 + " and " + name2 + " are not friends"));
        friendshipRepo.delete(f.getId());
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
}