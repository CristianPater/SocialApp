package org.example.service;


import org.example.models.Friendship;
import org.example.models.FriendRequest;
import org.example.models.RequestStatus;
import org.example.models.User;
import org.example.repository.Repository;
import org.example.service.misc.FriendSuggestion;
import org.example.service.misc.HistoryEntry;
import org.example.service.misc.HistoryType;
import org.example.service.misc.UserStat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/** Builds the reports of lab 8 from the data that already exists. */
public class ReportService {

    private final Repository<Integer, User> userRepo;
    private final Repository<Integer, Friendship> friendshipRepo;
    private final Repository<Long, FriendRequest> requestRepo;

    public ReportService(Repository<Integer, User> userRepo,
                         Repository<Integer, Friendship> friendshipRepo,
                         Repository<Long, FriendRequest> requestRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.requestRepo = requestRepo;
    }

    /** A period is valid when both dates are given and {@code from} is not after {@code to}. */
    public static boolean isValidPeriod(LocalDate from, LocalDate to) {
        return from != null && to != null && !from.isAfter(to);
    }

    /**
     * R1: the friendships created and the friend requests sent or received by
     * the user in the period (both dates included), oldest first.
     *
     * @return the entries, or an empty list if the period is invalid or nothing happened
     */
    public List<HistoryEntry> getHistory(int userId, LocalDate from, LocalDate to) {
        if (!isValidPeriod(from, to))
            return List.of();
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();     // end is exclusive

        Map<Integer, String> names = stream(userRepo.findAll())
                .collect(Collectors.toMap(User::getId, User::getName));

        Stream<HistoryEntry> friendships = stream(friendshipRepo.findAll())
                .filter(f -> f.getUserId1() == userId || f.getUserId2() == userId)
                .filter(f -> inPeriod(f.getCreatedAt(), start, end))
                .map(f -> {
                    int otherId = f.getUserId1() == userId ? f.getUserId2() : f.getUserId1();
                    return new HistoryEntry(f.getCreatedAt(), HistoryType.FRIENDSHIP,
                            names.getOrDefault(otherId, "?"), null);
                });

        Stream<HistoryEntry> requests = stream(requestRepo.findAll())
                .filter(r -> r.getFrom() == userId || r.getTo() == userId)
                .filter(r -> inPeriod(r.getDate(), start, end))
                .map(r -> {
                    boolean sent = r.getFrom() == userId;
                    int otherId = sent ? r.getTo() : r.getFrom();
                    return new HistoryEntry(r.getDate(),
                            sent ? HistoryType.REQUEST_SENT : HistoryType.REQUEST_RECEIVED,
                            names.getOrDefault(otherId, "?"), r.getStatus());
                });

        return Stream.concat(friendships, requests)
                .sorted(Comparator.comparing(HistoryEntry::date))
                .collect(Collectors.toList());
    }

    private static boolean inPeriod(LocalDateTime date, LocalDateTime start, LocalDateTime end) {
        return !date.isBefore(start) && date.isBefore(end);
    }

    private static <T> Stream<T> stream(Iterable<T> iterable) {
        return StreamSupport.stream(iterable.spliterator(), false);
    }

    /** Maps every user id that has friends to the set of their friends' ids. */
    private Map<Integer, Set<Integer>> friendsMap() {
        return stream(friendshipRepo.findAll())
                .flatMap(f -> Stream.of(
                        Map.entry(f.getUserId1(), f.getUserId2()),
                        Map.entry(f.getUserId2(), f.getUserId1())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toSet())));
    }

    /**
     * R2: the users with the most friends, most first; users with the same
     * number of friends are ordered by name.
     *
     * @param n how many users to return, must be positive
     * @throws IllegalArgumentException if n is not positive
     */
    public List<UserStat> getTopUsers(int n) {
        if (n <= 0)
            throw new IllegalArgumentException("n must be positive");
        Map<Integer, Set<Integer>> friends = friendsMap();
        return stream(userRepo.findAll())
                .map(u -> new UserStat(u, friends.getOrDefault(u.getId(), Set.of()).size()))
                .sorted(Comparator.comparingLong(UserStat::friendCount).reversed()
                        .thenComparing(s -> s.user().getName(), String.CASE_INSENSITIVE_ORDER))
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * R3: friends of the user's friends who are not yet friends with the user,
     * the ones with the most common friends first; ties are ordered by name.
     *
     * @return the suggestions, empty if the user has no friends or no one to suggest
     */
    public List<FriendSuggestion> getSuggestions(int userId) {
        Map<Integer, Set<Integer>> friends = friendsMap();
        Set<Integer> myFriends = friends.getOrDefault(userId, Set.of());
        Map<Integer, User> users = stream(userRepo.findAll())
                .collect(Collectors.toMap(User::getId, Function.identity()));

        Map<Integer, Long> commonCount = myFriends.stream()
                .flatMap(friendId -> friends.getOrDefault(friendId, Set.of()).stream())
                .filter(candidate -> candidate != userId && !myFriends.contains(candidate))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        return commonCount.entrySet().stream()
                .filter(e -> users.containsKey(e.getKey()))
                .map(e -> new FriendSuggestion(users.get(e.getKey()), e.getValue()))
                .sorted(Comparator.comparingLong(FriendSuggestion::commonFriends).reversed()
                        .thenComparing(s -> s.user().getName(), String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * R4a: how many friend requests the user sent or received, per status.
     * Every status is present, with 0 if there is no request in it.
     */
    public Map<RequestStatus, Long> getRequestCountsByStatus(int userId) {
        List<FriendRequest> mine = stream(requestRepo.findAll())
                .filter(r -> r.getFrom() == userId || r.getTo() == userId)
                .collect(Collectors.toList());
        return Arrays.stream(RequestStatus.values())
                .collect(Collectors.toMap(
                        status -> status,
                        status -> mine.stream().filter(r -> r.getStatus() == status).count(),
                        (a, b) -> a,
                        () -> new EnumMap<>(RequestStatus.class)));
    }

    /**
     * R4b: how many new friendships the user made in each month,
     * oldest month first. Months without new friendships are not listed.
     */
    public Map<YearMonth, Long> getNewFriendshipsPerMonth(int userId) {
        return stream(friendshipRepo.findAll())
                .filter(f -> f.getUserId1() == userId || f.getUserId2() == userId)
                .collect(Collectors.groupingBy(
                        f -> YearMonth.from(f.getCreatedAt()),
                        TreeMap::new,
                        Collectors.counting()));
    }
}
