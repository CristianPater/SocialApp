package org.example.service;

import org.example.models.Friendship;
import org.example.models.User;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public final class UserCriteria {

    private UserCriteria() { }

    public static Predicate<User> nameContains(String text) {
        String lower = text.toLowerCase();
        return user -> user.getName().toLowerCase().contains(lower);
    }

    public static Predicate<User> nameStartsWith(String prefix) {
        String lower = prefix.toLowerCase();
        return user -> user.getName().toLowerCase().startsWith(lower);
    }

    public static Predicate<User> withoutFriends(Iterable<Friendship> friendships) {
        Set<Integer> withFriends = new HashSet<>();
        for (Friendship f : friendships) {
            withFriends.add(f.getUserId1());
            withFriends.add(f.getUserId2());
        }
        return user -> !withFriends.contains(user.getId());
    }
}