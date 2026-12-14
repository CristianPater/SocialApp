
package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.example.exceptions.SocialNetworkException;
import org.example.models.User;
import org.example.service.UserService;

/**
 * Controller for adding and editing users.
 */
public class UserEditController {

    @FXML private Label windowTitle;
    @FXML private TextField nameField;
    @FXML private PasswordField passwordField;

    private UserService userService;
    private User user;

    /**
     * Injects the user service.
     */
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    /**
     * Sets the user being edited.
     * If null, the window is configured for adding a new user.
     */
    public void setUser(User user) {
        this.user = user;

        if (user == null) {
            windowTitle.setText("Add User");
        } else {
            windowTitle.setText("Edit User");
            nameField.setText(user.getName());
            passwordField.setText(user.getPassword());
        }
    }

    /**
     * Saves the new or updated user.
     */
    @FXML
    private void handleSave() {
        String name = nameField.getText().trim();
        String password = passwordField.getText();

        try {
            if (user == null) {
                userService.addUser(name, password);
            } else {
                userService.updateUser(user.getId(), name, password);
            }

            closeWindow();

        } catch (SocialNetworkException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(getOwner(), e.getMessage());
        }
    }

    /**
     * Closes the editor without saving.
     */
    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private Stage getOwner() {
        return (Stage) nameField.getScene().getWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}
