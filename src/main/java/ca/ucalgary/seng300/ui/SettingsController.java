package ca.ucalgary.seng300.ui;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.app.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the Settings window
 */
public class SettingsController {

    @FXML
    private TextField newUsernameField;

    @FXML
    private CheckBox keepSameUsernameCheckBox;

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private ClientNetworkingBus client;
    private LobbyUIController lobbyController;

    @FXML
    public void initialize() {
        client = MainApp.getNetworkingClient();
        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> handleCancel());
        
        // Toggle username field disabled when "keep same username" is checked
        keepSameUsernameCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            newUsernameField.setDisable(newVal);
            if (newVal) {
                newUsernameField.clear();
            }
        });
    }

    public void setLobbyController(LobbyUIController lobbyController) {
        this.lobbyController = lobbyController;
    }

    private void handleSave() {
        String newUsername = newUsernameField.getText().trim();
        String currentPassword = currentPasswordField.getText().trim();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        boolean keepSameUsername = keepSameUsernameCheckBox.isSelected();

        // Determine what the user is trying to change
        boolean changingUsername = !keepSameUsername && !newUsername.isEmpty();
        boolean changingPassword = !newPassword.isEmpty();

        // At least one field must be changing
        if (!changingUsername && !changingPassword) {
            showStatus("Please enter either a new username or password", false);
            return;
        }

        // Validate username if user is changing it
        if (changingUsername) {
            // Username cannot be empty
            if (newUsername.isEmpty()) {
                showStatus("Username cannot be empty", false);
                return;
            }
            
            // Check if new username is same as old
            if (newUsername.equals(MainApp.CurrentPlayer.getUsername())) {
                showStatus("New username must be different from current username", false);
                return;
            }
            
            // Validate username format (min 4 chars, starts with letter, alphanumeric + underscore)
            if (newUsername.length() < 4) {
                showStatus("Username must be at least 4 characters", false);
                return;
            }
            
            if (!Character.isLetter(newUsername.charAt(0))) {
                showStatus("Username must start with a letter", false);
                return;
            }
            
            for (char ch : newUsername.toCharArray()) {
                if (!Character.isLetterOrDigit(ch) && ch != '_') {
                    showStatus("Username can only contain letters, digits, and underscores", false);
                    return;
                }
            }
        }

        // Validate password if user is changing it
        if (changingPassword) {
            if (currentPassword.isEmpty()) {
                showStatus("Current password required to change password", false);
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                showStatus("Passwords do not match", false);
                return;
            }
            
            // Validate password format (6-20 chars, must have letter and digit)
            if (newPassword.length() < 6) {
                showStatus("Password must be at least 6 characters", false);
                return;
            }
            
            if (newPassword.length() > 20) {
                showStatus("Password must be at most 20 characters", false);
                return;
            }
            
            boolean hasLetter = false;
            boolean hasDigit = false;
            
            for (char ch : newPassword.toCharArray()) {
                if (Character.isLetter(ch)) hasLetter = true;
                if (Character.isDigit(ch)) hasDigit = true;
            }
            
            if (!hasLetter || !hasDigit) {
                showStatus("Password must contain both letters and digits", false);
                return;
            }
        }

        // Update username if changing it
        if (changingUsername) {
            String response = client.updateAccount(MainApp.CurrentPlayer.getPlayerId(), "username", newUsername);
            if (response.contains("success") || response.contains("Success")) {
                MainApp.CurrentPlayer.updateUsername(newUsername);
                if (lobbyController != null) {
                    lobbyController.updateUsernameDisplay(newUsername);
                }
                showStatus("Username updated successfully", true);
                newUsernameField.clear();
            } else {
                showStatus("Username update failed: " + response, false);
                return;
            }
        }

        // Update password if changing it
        if (changingPassword) {
            String response = client.updateAccount(MainApp.CurrentPlayer.getPlayerId(), "password", newPassword);
            if (response.contains("success") || response.contains("Success")) {
                showStatus("Password updated successfully", true);
                currentPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();
            } else {
                showStatus("Password update failed: " + response, false);
                return;
            }
        }

        // Close after successful update
        closeWindow();
    }

    private void handleCancel() {
        closeWindow();
    }

    private void showStatus(String message, boolean isSuccess) {
        statusLabel.setText(message);
        if (isSuccess) {
            statusLabel.setStyle("-fx-text-fill: #28c840;");
        } else {
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }
}

