package org.example.service;

import org.example.models.Friendship;
import org.example.models.User;
import org.example.repository.Repository;

import java.util.*;

public class CommunityService {

    private final Repository<Integer, User> userRepo;
    private final Repository<Integer, Friendship> friendshipRepo;

    public CommunityService(Repository<Integer, User> userRepo,
                            Repository<Integer, Friendship> friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    public int countCommunities() {
        return findCommunities(buildGraph()).size();
    }


    public List<String> mostSociableCommunity() {
        Map<Integer, List<Integer>> graph = buildGraph();
        List<Integer> best = new ArrayList<>();
        int bestLength = -1;

        for (List<Integer> community : findCommunities(graph)) {
            int length = longestPathIn(community, graph);
            if (length > bestLength) {
                bestLength = length;
                best = community;
            }
        }
        Collections.sort(best);

        List<String> names = new ArrayList<>();
        for (int id : best)
            userRepo.findOne(id).ifPresent(u -> names.add(u.getName()));
        return names;
    }

    private Map<Integer, List<Integer>> buildGraph() {
        //builds a graph out of the list of friendships
        Map<Integer, List<Integer>> graph = new TreeMap<>();

        for (User u : userRepo.findAll())
            graph.put(u.getId(), new ArrayList<>());

        for (Friendship f : friendshipRepo.findAll()) {
            List<Integer> first = graph.get(f.getUserId1());
            List<Integer> second = graph.get(f.getUserId2());
            if (first != null && second != null) {
                first.add(f.getUserId2());
                second.add(f.getUserId1());
            }
        }
        return graph;
    }

    private List<List<Integer>> findCommunities(Map<Integer, List<Integer>> graph) {
        Set<Integer> visited = new HashSet<>();
        List<List<Integer>> communities = new ArrayList<>();

        for (int userId : graph.keySet())
            if (!visited.contains(userId))
                communities.add(explore(userId, graph, visited));

        return communities;
    }

    private List<Integer> explore(int start, Map<Integer, List<Integer>> graph,
                                  Set<Integer> visited) {
        List<Integer> component = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(start);
        visited.add(start);

        while (!stack.isEmpty()) {
            int current = stack.pop();
            component.add(current);
            for (int neighbour : graph.get(current))
                if (visited.add(neighbour))
                    stack.push(neighbour);
        }
        return component;
    }

    private int longestPathIn(List<Integer> community, Map<Integer, List<Integer>> graph) {
        int longest = 0;
        for (int start : community)
            longest = Math.max(longest, longestFrom(start, graph, new HashSet<>()));
        return longest;
    }

    private int longestFrom(int current, Map<Integer, List<Integer>> graph,
                            Set<Integer> onPath) {
        onPath.add(current);
        int best = 0;
        for (int neighbour : graph.get(current))
            if (!onPath.contains(neighbour))
                best = Math.max(best, 1 + longestFrom(neighbour, graph, onPath));
        onPath.remove(current);
        return best;
    }
}