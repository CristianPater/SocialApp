package org.example.service.validator;

import org.example.exceptions.ServiceException;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.repository.Repository;

import java.util.HashSet;
import java.util.Set;

public class DataConsistencyChecker {

    private final Repository<Integer, User> userRepo;
    private final Repository<Integer, Friendship> friendshipRepo;

    public DataConsistencyChecker(Repository<Integer, User> userRepo,
                                  Repository<Integer, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    public void check() {
        Set<String> names = new HashSet<>();
        for (User u : userRepo.findAll())
            if (!names.add(u.getName().toLowerCase()))
                throw new ServiceException("users file: duplicate name " + u.getName());

        Set<String> pairs = new HashSet<>();
        for (Friendship f : friendshipRepo.findAll()) {
            int a = f.getUserId1(), b = f.getUserId2();
            if (userRepo.findOne(a).isEmpty() || userRepo.findOne(b).isEmpty())
                throw new ServiceException(
                        "friendships file: " + a + "-" + b + " refers to a user that does not exist");
            if (!pairs.add(Math.min(a, b) + "-" + Math.max(a, b)))    // same pair, either order
                throw new ServiceException("friendships file: duplicate friendship " + a + "-" + b);
        }
    }
}