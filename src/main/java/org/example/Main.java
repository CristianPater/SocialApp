package org.example;

import org.example.UI.ConsoleUI;
import org.example.exceptions.SocialNetworkException;
import org.example.exceptions.ValidationException;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.repository.*;
import org.example.service.CommunityService;
import org.example.service.FriendshipService;
import org.example.service.UserService;
import org.example.service.validator.DataConsistencyChecker;
import org.example.service.validator.FriendshipValidator;
import org.example.service.validator.UserValidator;
import org.example.service.validator.Validator;

public class Main {
    public static void main(String[] args) {
        try {
            Validator<User> startsWithUppercase = user -> {
                if (!Character.isUpperCase(user.getName().charAt(0)))
                    throw new ValidationException("Name must start with an uppercase letter.");
            };

            Validator<User> userValidator = new UserValidator().andThen(startsWithUppercase);
            Validator<Friendship> friendshipValidator = new FriendshipValidator();

            RepositoryFactory factory = new RepositoryFactory(new RepositoryConfig());
            Repository<Integer, User> userRepo =
                    factory.createUserRepository(userValidator);
            Repository<Integer, Friendship> friendshipRepo =
                    factory.createFriendshipRepository(friendshipValidator);

            new DataConsistencyChecker(userRepo, friendshipRepo).check();

            // services and UI exactly as before
            UserService userService =
                    new UserService(userRepo, friendshipRepo, userValidator);
            FriendshipService friendshipService =
                    new FriendshipService(userRepo, friendshipRepo, friendshipValidator);
            CommunityService communityService =
                    new CommunityService(userRepo, friendshipRepo);

            new ConsoleUI(userService, friendshipService, communityService).run();
        } catch (SocialNetworkException e) {
        System.out.println("Startup failed: " + e.getMessage());
        if (e.getCause() != null)
            System.out.println("Cause: " + e.getCause().getMessage());
    }
    }
}