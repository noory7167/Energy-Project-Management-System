
package com.energy.pmu.controllers;

import com.energy.pmu.database.UserDAO;
import com.energy.pmu.model.User;
import com.energy.pmu.security.UserSession;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

public class MyProfileController {

    @FXML private Label lblInitials;
    @FXML private Label lblFullName;
    @FXML private Label lblUsername;
    @FXML private Label lblRole;

    @FXML private Label lblPersonalIcon;
    @FXML private Label lblSecurityIcon;

    @FXML private TextField txtFullName;
    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private TextField txtRole;

    @FXML private Button btnEdit;
    @FXML private HBox editActions;
    @FXML private Label lblProfileMessage;

    @FXML private VBox passwordForm;

    @FXML private PasswordField txtCurrentPassword;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;

    @FXML private Label lblPasswordMessage;

    private final UserDAO userDAO = new UserDAO();

    private User currentUser;

    @FXML
    private void initialize() {

        currentUser = UserSession.getCurrentUser();

        if (currentUser == null) {
            throw new IllegalStateException(
                    "No authenticated user.");
        }

        setupIcons();
        loadUserData();
        setEditing(false);
    }

    // =========================
    // ICONS
    // =========================

    private void setupIcons() {

        lblPersonalIcon.setGraphic(
                createIcon(Feather.USER));

        lblSecurityIcon.setGraphic(
                createIcon(Feather.SHIELD));

        btnEdit.setGraphic(
                createIcon(Feather.EDIT_2));
    }

    private FontIcon createIcon(Feather icon) {

        FontIcon fontIcon = new FontIcon(icon);

        fontIcon.setIconSize(20);
        fontIcon.setIconColor(Color.web("#168B70"));

        return fontIcon;
    }

    // =========================
    // LOAD USER INFORMATION
    // =========================

    private void loadUserData() {

        lblFullName.setText(currentUser.getFullName());

        lblUsername.setText(
                "@" + currentUser.getUsername());

        lblRole.setText(currentUser.getRole());

        lblInitials.setText(
                getInitials(currentUser.getFullName()));

        txtFullName.setText(currentUser.getFullName());

        txtUsername.setText(currentUser.getUsername());

        txtEmail.setText(
                currentUser.getEmailAddress() == null
                ? ""
                : currentUser.getEmailAddress());

        txtRole.setText(currentUser.getRole());
    }

    private String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "U";
        }

        String[] parts = name.trim().split("\\s+");

        String initials = parts[0].substring(0, 1);

        if (parts.length > 1) {

            initials += parts[parts.length - 1]
                    .substring(0, 1);
        }

        return initials.toUpperCase();
    }

    // =========================
    // EDIT PROFILE
    // =========================

    @FXML
    private void enableEditing() {

        lblProfileMessage.setText("");

        setEditing(true);

        txtFullName.requestFocus();
    }

    private void setEditing(boolean editing) {

        txtFullName.setEditable(editing);
        txtEmail.setEditable(editing);

        txtUsername.setEditable(false);
        txtRole.setEditable(false);

        editActions.setVisible(editing);
        editActions.setManaged(editing);

        btnEdit.setDisable(editing);
    }

    @FXML
    private void cancelEditing() {

        loadUserData();

        setEditing(false);

        lblProfileMessage.setText("");
    }

    @FXML
    private void saveProfile() {

        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();

        if (fullName.isEmpty()) {

            showMessage(lblProfileMessage,
                    "Full name is required.", false);
            return;
        }

        if (fullName.length() > 150) {

            showMessage(lblProfileMessage,
                    "Full name is too long.", false);
            return;
        }

        if (email.length() > 150) {

            showMessage(lblProfileMessage,
                    "Email address is too long.", false);
            return;
        }

        if (!email.isEmpty()
                && !email.matches(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            showMessage(lblProfileMessage,
                    "Enter a valid email address.", false);
            return;
        }

        try {

            boolean updated = userDAO.updateProfile(
                    currentUser.getUserId(),
                    fullName,
                    email
            );

            if (!updated) {

                showMessage(lblProfileMessage,
                        "Unable to update profile.", false);
                return;
            }

            currentUser = new User(
                    currentUser.getUserId(),
                    fullName,
                    currentUser.getUsername(),
                    email.isEmpty() ? null : email,
                    currentUser.getRole()
            );

            UserSession.login(currentUser);

            MainLayoutController main =
                    MainLayoutController.getInstance();

            if (main != null) {
                main.refreshUserInfo();
            }

            loadUserData();
            setEditing(false);

            showMessage(lblProfileMessage,
                    "Profile updated successfully.", true);

        } catch (SQLException e) {

            showMessage(lblProfileMessage,
                    "Database error. Please try again.",
                    false);
        }
    }

    // =========================
    // PASSWORD FORM
    // =========================

    @FXML
    public void showPasswordForm() {

        passwordForm.setVisible(true);
        passwordForm.setManaged(true);

        lblPasswordMessage.setText("");

        txtCurrentPassword.requestFocus();
    }

    @FXML
    private void hidePasswordForm() {

        clearPasswordFields();

        passwordForm.setVisible(false);
        passwordForm.setManaged(false);

        lblPasswordMessage.setText("");
    }

    private void clearPasswordFields() {

        txtCurrentPassword.clear();
        txtNewPassword.clear();
        txtConfirmPassword.clear();
    }

    // =========================
    // CHANGE PASSWORD
    // =========================

    @FXML
    private void changePassword() {

        String currentPassword =
                txtCurrentPassword.getText();

        String newPassword =
                txtNewPassword.getText();

        String confirmation =
                txtConfirmPassword.getText();

        if (currentPassword.isEmpty()
                || newPassword.isEmpty()
                || confirmation.isEmpty()) {

            showMessage(lblPasswordMessage,
                    "Please complete all password fields.",
                    false);
            return;
        }

        if (newPassword.length() < 12) {

            showMessage(lblPasswordMessage,
                    "Password must contain at least 12 characters.",
                    false);
            return;
        }

        if (!newPassword.equals(confirmation)) {

            showMessage(lblPasswordMessage,
                    "Passwords do not match.", false);
            return;
        }

        if (currentPassword.equals(newPassword)) {

            showMessage(lblPasswordMessage,
                    "Choose a different password.", false);
            return;
        }

        try {

            boolean changed = userDAO.changePassword(
                    currentUser.getUserId(),
                    currentPassword,
                    newPassword
            );

            if (!changed) {

                showMessage(lblPasswordMessage,
                        "Current password is incorrect.",
                        false);
                return;
            }

            clearPasswordFields();

            showMessage(lblPasswordMessage,
                    "Password updated successfully.", true);

        } catch (SQLException e) {

            showMessage(lblPasswordMessage,
                    "Database error. Please try again.",
                    false);
        }
    }

    // =========================
    // UNSAVED CHANGES
    // =========================

    public boolean confirmLeavePage() {

        boolean profileChanged =
                !txtFullName.getText().trim().equals(
                        currentUser.getFullName())
                || !txtEmail.getText().trim().equals(
                        currentUser.getEmailAddress() == null
                        ? ""
                        : currentUser.getEmailAddress());

        boolean passwordChanged =
                !txtCurrentPassword.getText().isEmpty()
                || !txtNewPassword.getText().isEmpty()
                || !txtConfirmPassword.getText().isEmpty();

        if (!profileChanged && !passwordChanged) {
            return true;
        }

        Alert alert =
                new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Unsaved Changes");

        alert.setHeaderText("You have unsaved changes.");

        alert.setContentText(
                "Leave this page without saving?");

        return alert.showAndWait()
                .orElse(ButtonType.CANCEL)
                == ButtonType.OK;
    }

    // =========================
    // FEEDBACK MESSAGES
    // =========================

    private void showMessage(
            Label label,
            String message,
            boolean success) {

        label.setText(message);

        label.setStyle(
                "-fx-font-size: 13px;"
                + "-fx-text-fill: "
                + (success ? "#168B70" : "#DC2626")
                + ";");
    }
}
