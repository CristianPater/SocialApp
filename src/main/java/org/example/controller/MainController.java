package org.example.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import org.example.exceptions.SocialNetworkException;
import org.example.models.FriendRequest;
import org.example.models.User;
import org.example.observer.ChangeEvent;
import org.example.observer.Observer;
import org.example.service.UserService;
import org.example.service.FriendshipService;
import org.example.service.FriendRequestService;
import org.example.service.ReportService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the main social network window.
 * Handles users, friendships and received friend requests.
 */
public class MainController implements Observer<ChangeEvent> {

    private static final int USERS_PAGE_SIZE = 10;
    private static final int FRIENDS_PAGE_SIZE = 5;

    private UserService userService;
    private FriendshipService friendshipService;
    private FriendRequestService requestService;
    private ReportService reportService;

    private User currentUser;

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> userIdColumn;
    @FXML private TableColumn<User, String> userNameColumn;
    @FXML private Pagination usersPagination;

    @FXML private ComboBox<User> recipientComboBox;

    @FXML private TableView<User> friendsTable;
    @FXML private TableColumn<User, Integer> friendIdColumn;
    @FXML private TableColumn<User, String> friendNameColumn;
    @FXML private Pagination friendsPagination;

    @FXML private TableView<FriendRequest> requestsTable;
    @FXML private TableColumn<FriendRequest, Long> requestIdColumn;
    @FXML private TableColumn<FriendRequest, String> requestSenderColumn;
    @FXML private TableColumn<FriendRequest, String> requestDateColumn;
    @FXML private TableColumn<FriendRequest, String> requestStatusColumn;

    /**
     * Initializes the table columns and selection listeners.
     */
    @FXML
    public void initialize() {
        userIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("id"));
        userNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name"));

        friendIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("id"));
        friendNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name"));

        requestIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        requestSenderColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        findUserName(cell.getValue().getFrom())));

        requestDateColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getDate().toString()));

        requestStatusColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getStatus().toString()));

        recipientComboBox.setConverter(new StringConverter<User>() {
            @Override
            public String toString(User user) {
                return user == null ? "" : user.getName();
            }

            @Override
            public User fromString(String string) {
                return null;
            }
        });

        usersPagination.currentPageIndexProperty().addListener(
                (observable, oldValue, newValue) -> refreshUsersPage());

        friendsPagination.currentPageIndexProperty().addListener(
                (observable, oldValue, newValue) -> refreshFriendsPage());

        usersTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldUser, newUser) -> {
                    currentUser = newUser;
                    refreshFriends();
                    refreshRequests();
                    refreshRecipients();
                });
    }

    /**
     * Injects the application services and registers this controller
     * as an observer. The report service is not observed: reports are
     * computed on request.
     */
    public void setServices(UserService userService,
                            FriendshipService friendshipService,
                            FriendRequestService requestService,
                            ReportService reportService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.requestService = requestService;
        this.reportService = reportService;

        userService.addObserver(this);
        friendshipService.addObserver(this);
        requestService.addObserver(this);

        refreshUsers();
        refreshFriends();
        refreshRequests();
        refreshRecipients();
    }

    /**
     * Reloads the users table and updates its pagination.
     */
    private void refreshUsers() {
        int selectedUserId = currentUser == null ? -1 : currentUser.getId();

        int pageCount = userService.getTotalPages(USERS_PAGE_SIZE);
        usersPagination.setPageCount(pageCount);

        int currentPage = usersPagination.getCurrentPageIndex();

        if (currentPage >= pageCount) {
            usersPagination.setCurrentPageIndex(pageCount - 1);
        }

        refreshUsersPage();

        // Restore the selection after refreshing the table.
        if (selectedUserId != -1) {
            usersTable.getItems().stream()
                    .filter(user -> user.getId() == selectedUserId)
                    .findFirst()
                    .ifPresent(user -> usersTable.getSelectionModel()
                            .select(user));
        }

        refreshRecipients();
    }

    /**
     * Loads the currently selected users page.
     */
    private void refreshUsersPage() {
        if (userService == null) return;

        List<User> users = userService.getUsersPage(
                usersPagination.getCurrentPageIndex(),
                USERS_PAGE_SIZE);

        usersTable.setItems(FXCollections.observableArrayList(users));
    }

    /**
     * Reloads the selected user's friends and updates pagination.
     */
    private void refreshFriends() {
        if (friendshipService == null || currentUser == null) {
            friendsTable.setItems(FXCollections.observableArrayList());
            friendsPagination.setPageCount(1);
            return;
        }

        int pageCount = friendshipService.getFriendsTotalPages(
                currentUser.getId(), FRIENDS_PAGE_SIZE);

        friendsPagination.setPageCount(pageCount);

        if (friendsPagination.getCurrentPageIndex() >= pageCount) {
            friendsPagination.setCurrentPageIndex(0);
        }

        refreshFriendsPage();
    }

    /**
     * Loads the currently selected friends page.
     */
    private void refreshFriendsPage() {
        if (friendshipService == null || currentUser == null) return;

        List<User> friends = friendshipService.getFriendsPage(
                currentUser.getId(),
                friendsPagination.getCurrentPageIndex(),
                FRIENDS_PAGE_SIZE);

        friendsTable.setItems(FXCollections.observableArrayList(friends));
    }

    /**
     * Reloads the requests received by the selected user.
     */
    private void refreshRequests() {
        if (requestService == null || currentUser == null) {
            requestsTable.setItems(FXCollections.observableArrayList());
            return;
        }

        List<FriendRequest> requests =
                requestService.getReceivedRequests(currentUser.getId());

        requestsTable.setItems(FXCollections.observableArrayList(requests));
    }

    /**
     * Updates the recipient selection with users other than the current user
     * and users who are already friends with the current user.
     */
    private void refreshRecipients() {
        if (userService == null) return;

        List<User> recipients = new ArrayList<>();

        for (User user : userService.getAllUsers()) {
            if (currentUser == null ||
                    (user.getId() != currentUser.getId()
                            && !friendshipService.areFriends(
                            currentUser.getId(), user.getId()))) {
                recipients.add(user);
            }
        }

        recipientComboBox.setItems(
                FXCollections.observableArrayList(recipients));
    }

    /**
     * Finds a user's name by their ID.
     */
    private String findUserName(int userId) {
        if (userService == null) return "";

        for (User user : userService.getAllUsers()) {
            if (user.getId() == userId) {
                return user.getName();
            }
        }

        return "Unknown user";
    }

    /**
     * Opens the user editor for creating a new user.
     */
    @FXML
    private void handleAddUser() {
        openUserEditor(null);
    }

    /**
     * Opens the user editor for the selected user.
     */
    @FXML
    private void handleEditUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Please select a user to edit.");
            return;
        }

        openUserEditor(selected);
    }

    /**
     * Opens the user editor window.
     */
    private void openUserEditor(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/user-edit.fxml"));

            Parent root = loader.load();

            UserEditController controller = loader.getController();
            controller.setUserService(userService);
            controller.setUser(user);

            Stage stage = new Stage();
            stage.setTitle(user == null ? "Add User" : "Edit User");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(getOwner());
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Could not open the user editor: " + e.getMessage());
        }
    }

    /**
     * Opens the reports window for the selected user. The window is not
     * modal, so the main window stays usable while a report is open.
     */
    @FXML
    private void handleOpenReports() {
        if (currentUser == null) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Please select a user first.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/reports-view.fxml"));

            Parent root = loader.load();

            ReportsController controller = loader.getController();
            controller.setData(reportService, currentUser);

            Stage stage = new Stage();
            stage.setTitle("Reports - " + currentUser.getName());
            stage.initOwner(getOwner());
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Could not open the reports window: " + e.getMessage());
        }
    }

    /**
     * Deletes the selected user after confirmation.
     */
    @FXML
    private void handleDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Please select a user to delete.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.initOwner(getOwner());
        confirmation.setTitle("Delete User");
        confirmation.setHeaderText("Delete " + selected.getName() + "?");
        confirmation.setContentText(
                "This will also remove their friendships and friend requests.");

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                userService.removeUser(selected.getName());
                currentUser = null;
                refreshUsers();
                refreshFriends();
                refreshRequests();
                refreshRecipients();

            } catch (SocialNetworkException | IllegalArgumentException e) {
                MessageAlert.showErrorMessage(getOwner(), e.getMessage());
            }
        }
    }

    /**
     * Sends a friend request from the selected user to the chosen recipient.
     */
    @FXML
    private void handleSendRequest() {
        if (currentUser == null) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Please select a user first.");
            return;
        }

        User recipient = recipientComboBox.getValue();

        if (recipient == null) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Please select a recipient.");
            return;
        }

        try {
            requestService.sendRequest(
                    currentUser.getId(), recipient.getId());

            MessageAlert.showMessage(getOwner(),
                    Alert.AlertType.INFORMATION,
                    "Friend request",
                    "Friend request sent to " + recipient.getName() + ".");

            recipientComboBox.getSelectionModel().clearSelection();

        } catch (SocialNetworkException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(getOwner(), e.getMessage());
        }
    }

    /**
     * Accepts the selected received friend request.
     */
    @FXML
    private void handleAcceptRequest() {
        answerSelectedRequest(true);
    }

    /**
     * Rejects the selected received friend request.
     */
    @FXML
    private void handleRejectRequest() {
        answerSelectedRequest(false);
    }

    /**
     * Accepts or rejects the currently selected request.
     */
    private void answerSelectedRequest(boolean accept) {
        if (currentUser == null) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Please select a user first.");
            return;
        }

        FriendRequest selected =
                requestsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            MessageAlert.showErrorMessage(getOwner(),
                    "Please select a friend request.");
            return;
        }

        try {
            if (accept) {
                requestService.approveRequest(
                        selected.getId(), currentUser.getId());
            } else {
                requestService.rejectRequest(
                        selected.getId(), currentUser.getId());
            }

            refreshRequests();

        } catch (SocialNetworkException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(getOwner(), e.getMessage());
        }
    }

    /**
     * Returns the main window.
     */
    private Stage getOwner() {
        return usersTable == null || usersTable.getScene() == null
                ? null
                : (Stage) usersTable.getScene().getWindow();
    }

    /**
     * Refreshes the relevant tables when a service reports a change.
     */
    @Override
    public void update(ChangeEvent event) {
        if (userService == null) return;

        switch (event) {
            case USERS_CHANGED:
                refreshUsers();
                refreshFriends();
                refreshRequests();
                refreshRecipients();
                break;

            case FRIENDSHIPS_CHANGED:
                refreshFriends();
                refreshRecipients();
                break;

            case REQUESTS_CHANGED:
                refreshRequests();
                break;
        }
    }
}