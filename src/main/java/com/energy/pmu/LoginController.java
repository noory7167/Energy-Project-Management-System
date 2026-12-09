
package com.energy.pmu;

import com.energy.pmu.database.UserDAO;
import com.energy.pmu.model.User;
import com.energy.pmu.security.UserSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.prefs.Preferences;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;
    @FXML private CheckBox rememberUsername;
    @FXML private Button signInButton;
    @FXML private ImageView eyeIcon;
    @FXML private Label errorLabel;

    private boolean passwordVisible = false;

    private Image eyeClosedImage;
    private Image eyeOpenImage;

    private final Tooltip eyeTooltip =
            new Tooltip("Show password");

    private final UserDAO userDAO = new UserDAO();

    private final Preferences prefs =
            Preferences.userNodeForPackage(
                    LoginController.class);

    @FXML
    private void initialize() {

        UserSession.logout();

        errorLabel.setText("");

        // Password visibility
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        visiblePasswordField.textProperty()
                .bindBidirectional(
                        passwordField.textProperty());

        // Eye icons
        eyeClosedImage = eyeIcon.getImage();

        var resource =
                getClass().getResource("images/eye.png");

        if (resource != null) {
            eyeOpenImage =
                    new Image(resource.toExternalForm());
        }

        Tooltip.install(eyeIcon, eyeTooltip);

        eyeIcon.setOnMouseClicked(
                e -> togglePassword());

        // Sign in actions
        signInButton.setOnAction(e -> handleSignIn());

        usernameField.setOnAction(e -> handleSignIn());

        passwordField.setOnAction(e -> handleSignIn());

        visiblePasswordField.setOnAction(
                e -> handleSignIn());

        // Remember username
        String savedUsername = prefs.get("username", "");

        usernameField.setText(savedUsername);

        rememberUsername.setSelected(
                !savedUsername.isEmpty());

        rememberUsername.setOnAction(e -> {

            if (!rememberUsername.isSelected()) {
                prefs.remove("username");
            }
        });

        // Clear messages when typing
        usernameField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        errorLabel.setText(""));

        passwordField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        errorLabel.setText(""));
    }

    private void handleSignIn() {

        errorLabel.setText("");
        UserSession.logout();

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validate fields
        if (username.isEmpty()) {

            showError("Please enter your username.");
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {

            showError("Please enter your password.");

            if (passwordVisible) {
                visiblePasswordField.requestFocus();
            } else {
                passwordField.requestFocus();
            }

            return;
        }

        // Database authentication
        try {

            User user =
                    userDAO.authenticate(username, password);

            if (user == null) {

                showError("Invalid username or password.");
                return;
            }

            // Save username only
            if (rememberUsername.isSelected()) {
                prefs.put("username", username);
            } else {
                prefs.remove("username");
            }

            // Start user session
            UserSession.login(user);

            passwordField.clear();

            if (passwordVisible) {
                togglePassword();
            }

            showSuccess("Login successful!");

            // Open dashboard
            openDashboard();

        } catch (SQLException e) {

            UserSession.logout();

            showError("Database error. Please try again.");
        }
    }

    private void togglePassword() {

        passwordVisible = !passwordVisible;

        passwordField.setVisible(!passwordVisible);
        passwordField.setManaged(!passwordVisible);

        visiblePasswordField.setVisible(passwordVisible);
        visiblePasswordField.setManaged(passwordVisible);

        if (passwordVisible) {

            if (eyeOpenImage != null) {
                eyeIcon.setImage(eyeOpenImage);
            }

            eyeTooltip.setText("Hide password");

            visiblePasswordField.requestFocus();

            visiblePasswordField.positionCaret(
                    visiblePasswordField.getLength());

        } else {

            eyeIcon.setImage(eyeClosedImage);

            eyeTooltip.setText("Show password");

            passwordField.requestFocus();

            passwordField.positionCaret(
                    passwordField.getLength());
        }
    }

    private void showError(String message) {

        errorLabel.setStyle(
                "-fx-text-fill: #DC2626;"
                + "-fx-font-size: 12px;");

        errorLabel.setText(message);
    }

    private void showSuccess(String message) {

        errorLabel.setStyle(
                "-fx-text-fill: #168B70;"
                + "-fx-font-size: 12px;");

        errorLabel.setText(message);
    }

    private void openDashboard() {

        if (App.class.getResource("dashboard.fxml") == null) {
            return;
        }

        try {

            App.setRoot("dashboard");

        } catch (IOException | RuntimeException e) {

            UserSession.logout();

            showError("Unable to open dashboard.");
        }
    }
}
