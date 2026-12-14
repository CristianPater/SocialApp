package org.example.UI;

import org.example.exceptions.SocialNetworkException;
import org.example.misc.FriendPair;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.service.CommunityService;
import org.example.service.FriendshipService;
import org.example.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

    private final UserService userService;
    private final FriendshipService friendshipService;
    private final CommunityService communityService;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(UserService userService, FriendshipService friendshipService,
                     CommunityService communityService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.communityService = communityService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String option = scanner.nextLine().trim();
            try {
                switch (option) {
                    case "1" -> addUser();
                    case "2" -> removeUser();
                    case "3" -> addFriendship();
                    case "4" -> removeFriendship();
                    case "5" -> listUsers();
                    case "6" -> listFriendships();
                    case "7" -> countCommunities();
                    case "8" -> mostSociableCommunity();
                    case "9"  -> printUsers(userService.searchByName(readLine("Name contains: ")));
                    case "10" -> printUsers(userService.usersWithoutFriends());
                    case "11" -> printUsers(userService.searchByNameWithFriends(readLine("Name contains: ")));
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (SocialNetworkException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("""
                
                1. Add user
                2. Remove user
                3. Add friendship
                4. Remove friendship
                5. List users
                6. List friendships
                7. Number of communities
                8. Most sociable community
                0. Exit""");
        System.out.print("> ");
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private void addUser() {
        String name = readLine("Name: ");
        String password = readLine("Password: ");
        userService.addUser(name, password);
        System.out.println("User " + name + " added.");
    }

    private void removeUser() {
        User removed = userService.removeUser(readLine("User name: "));
        System.out.println("Removed user " + removed.getName());
    }

    private void addFriendship() {
        String name1 = readLine("First user name: ");
        String name2 = readLine("Second user name: ");
        friendshipService.addFriendship(name1, name2);
        System.out.println("Friendship added.");
    }

    private void removeFriendship() {
        String name1 = readLine("First user name: ");
        String name2 = readLine("Second user name: ");
        friendshipService.removeFriendship(name1, name2);
        System.out.println("Friendship removed.");
    }

    private void listUsers() {
        for (User u : userService.getAllUsers())
            System.out.println(u.getName());
    }

    private void listFriendships() {
        for (FriendPair p : friendshipService.getFriendPairs())
            System.out.println(p.firstName() + " - " + p.secondName());
    }

    private void mostSociableCommunity() {
        List<String> community = communityService.mostSociableCommunity();
        if (community.isEmpty()) {
            System.out.println("There are no communities yet.");
            return;
        }
        System.out.println("Most sociable community:");
        for (String name : community)
            System.out.println("  " + name);
    }

    private void printUsers(List<User> users) {
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        for (User u : users)
            System.out.println(u.getName());
    }

    private void countCommunities() {
        System.out.println("Communities: " + communityService.countCommunities());
    }

}