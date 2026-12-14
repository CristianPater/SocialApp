package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.controller.MainController;
import org.example.controller.MessageAlert;
import org.example.exceptions.SocialNetworkException;
import org.example.exceptions.ValidationException;
import org.example.models.Friendship;
import org.example.models.User;
import org.example.repository.*;
import org.example.service.FriendRequestService;
import org.example.service.FriendshipService;
import org.example.service.ReportService;
import org.example.service.UserService;
import org.example.service.validator.FriendshipValidator;
import org.example.service.validator.UserValidator;
import org.example.service.validator.Validator;

import java.io.IOException;

public class StartApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        try {
            Validator<User> startsWithUppercase = user -> {
                if (!Character.isUpperCase(user.getName().charAt(0)))
                    throw new ValidationException("Name must start with an uppercase letter.");
            };
            Validator<User> userValidator = new UserValidator().andThen(startsWithUppercase);
            Validator<Friendship> friendshipValidator = new FriendshipValidator();

            RepositoryConfig config = new RepositoryConfig();
            RepositoryFactory factory = new RepositoryFactory(config);
            Repository<Integer, User> userRepo = factory.createUserRepository(userValidator);
            Repository<Integer, Friendship> friendshipRepo =
                    factory.createFriendshipRepository(friendshipValidator);
            FriendRequestDbRepository requestRepo = new FriendRequestDbRepository(
                    config.getDbUrl(), config.getDbUser(), config.getDbPassword());

            UserService userService = new UserService(userRepo, friendshipRepo, userValidator);
            FriendshipService friendshipService =
                    new FriendshipService(userRepo, friendshipRepo, friendshipValidator);
            FriendRequestService requestService =
                    new FriendRequestService(requestRepo, userRepo, friendshipService);
            ReportService reportService =
                    new ReportService(userRepo, friendshipRepo, requestRepo);

            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("main-view.fxml"));
            Scene scene = new Scene(loader.load(), 1100, 750);
            MainController controller = loader.getController();
            controller.setServices(userService, friendshipService, requestService, reportService);

            stage.setTitle("Social Network");
            stage.setScene(scene);
            stage.show();
        } catch (SocialNetworkException e) {
            MessageAlert.showErrorMessage(null, "Startup failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}