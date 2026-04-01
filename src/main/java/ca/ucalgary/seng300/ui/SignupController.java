package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.service.RegistrationStatus;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Controls view of signup screen and switches to lobby once user is registered.
 */
public class SignupController {

    @FXML
    private VBox signupRoot;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Text passwordStatus;

    @FXML
    private TextField passwordVisible;

    @FXML
    private PasswordField retypePasswordField;

    @FXML
    private TextField retypePasswordVisible;

    @FXML
    private CheckBox showPasswordCheckbox;

    @FXML
    private Button signupButton;

    @FXML
    private TextField usernameField;

    @FXML
    private Text usernameStatus;

    private final PlatformCore platformCore = MainApp.getPlatformCore();

    /**
        * Toggle password visibility as the checkbox is checked off or not.
     */
    public void togglePassword() {
        if (showPasswordCheckbox.isSelected()) {
            passwordVisible.setText(passwordField.getText());
            retypePasswordVisible.setText(retypePasswordField.getText());
            passwordVisible.setVisible(true);
            retypePasswordVisible.setVisible(true);
            passwordField.setVisible(false);
            retypePasswordField.setVisible(false);
            showPasswordCheckbox.setText("Hide");
        } else {
            passwordField.setText(passwordVisible.getText());
            retypePasswordField.setText(retypePasswordVisible.getText());
            passwordField.setVisible(true);
            retypePasswordField.setVisible(true);
            passwordVisible.setVisible(false);
            retypePasswordVisible.setVisible(false);
            showPasswordCheckbox.setText("Show");
        }
        updateSignupButtonState();
    }

    /**
     * Handles clicking sign up button. Validates passwords then navigates back to login.
     *
     * @param event action triggered by sign up button
     */
    public void signup(ActionEvent event) {
        usernameStatus.setVisible(false);
        passwordStatus.setVisible(false);

        String username;
        if (usernameField.getText() == null) {
            username = "";
        } else {
            username = usernameField.getText().trim();
        }
        String password;
        String retypePassword;
        if (passwordField.isVisible()) {
            password = passwordField.getText();
            retypePassword = retypePasswordField.getText();
        } else {
            password = passwordVisible.getText();
            retypePassword = retypePasswordVisible.getText();
        }

        if (!Objects.equals(password, retypePassword)) {
            showPasswordError("Passwords do not match.");
            return;
        }

        RegistrationStatus registrationStatus = platformCore.register(username, password);
        switch (registrationStatus) {
            case SUCCESS -> switchToLogin(event);
            case USERNAME_EXISTS -> showUsernameError("Username already exists.");
            case PERSISTENCE_ERROR -> showUsernameError("Unable to create account right now. Please try again.");
            case USERNAME_TOO_SHORT -> showUsernameError("Username must be at least 4 characters long.");
            case USERNAME_STARTS_WITH_NUMBER -> showUsernameError("Username must not start with a number.");
            case USERNAME_MISSING_LETTER -> showUsernameError("Username must contain at least one letter.");
            case USERNAME_INVALID_SYMBOL -> showUsernameError("Username can only contain letters, numbers, and underscores.");
            case PASSWORD_EMPTY -> showPasswordError("Password must not be empty.");
            case PASSWORD_TOO_SHORT -> showPasswordError("Password must be at least 6 characters long.");
            case PASSWORD_TOO_LONG -> showPasswordError("Password must be at most 20 characters long.");
            case PASSWORD_MISSING_LETTER -> showPasswordError("Password must contain at least one letter.");
            case PASSWORD_MISSING_NUMBER -> showPasswordError("Password must contain at least one number.");
            case PASSWORD_HAS_SPACE -> showPasswordError("Password must not contain spaces.");
            default -> showUsernameError("Signup failed. Please check your input and try again.");
        }
    }

    /**
     * Handles clicking the log in text. Switches to login screen.
     *
     * @param event action triggered by log in text
     */
    public void switchToLogin(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Login.fxml"),
                    "Resource not found: /ca.ucalgary.seng300/Login.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle("Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load login UI: " + e.getMessage());
        }
    }

    /**
     * Initializes signup screen by hiding all status labels.
     */
    @FXML
    public void initialize() {
        usernameStatus.setVisible(false);
        passwordStatus.setVisible(false);
        passwordVisible.setVisible(false);
        retypePasswordVisible.setVisible(false);
        showPasswordCheckbox.setSelected(false);
        showPasswordCheckbox.setText("Show");

        usernameField.textProperty().addListener((obs, oldVal, newVal) -> updateSignupButtonState());
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> updateSignupButtonState());
        passwordVisible.textProperty().addListener((obs, oldVal, newVal) -> updateSignupButtonState());
        retypePasswordField.textProperty().addListener((obs, oldVal, newVal) -> updateSignupButtonState());
        retypePasswordVisible.textProperty().addListener((obs, oldVal, newVal) -> updateSignupButtonState());
        updateSignupButtonState();

        Platform.runLater(() -> signupRoot.requestFocus());
    }

    private void updateSignupButtonState() {
        String username;
        if (usernameField.getText() == null) {
            username = "";
        } else {
            username = usernameField.getText().trim();
        }

        String password;
        if (passwordField.isVisible()) {
            password = passwordField.getText();
        } else {
            password = passwordVisible.getText();
        }

        String retypePassword;
        if (retypePasswordField.isVisible()) {
            retypePassword = retypePasswordField.getText();
        } else {
            retypePassword = retypePasswordVisible.getText();
        }

        boolean isReady = !username.isEmpty()
                && password != null && !password.isBlank()
                && retypePassword != null && !retypePassword.isBlank();

        signupButton.setDisable(!isReady);
    }

    private void showUsernameError(String message) {
        usernameStatus.setText(message);
        usernameStatus.setVisible(true);
        passwordStatus.setVisible(false);
    }

    private void showPasswordError(String message) {
        passwordStatus.setText(message);
        passwordStatus.setVisible(true);
        usernameStatus.setVisible(false);
    }

    @FXML
    public void showUsernameRequirements() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Username Requirements");
        alert.setHeaderText("A valid username");
        alert.setContentText("""
            - Must not start with a number
            - Must contain only letters, numbers, and underscores
            - Must be at least 4 characters long
            - Must contain at least one letter
            """);
        alert.getButtonTypes().setAll(ButtonType.OK);
        alert.showAndWait();
    }

    @FXML
    public void showPasswordRequirements() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Password Requirements");
        alert.setHeaderText("A valid password");
        alert.setContentText("""
            - Must not be empty
            - Must be 6 to 20 characters
            - Must include at least one letter
            - Must include at least one number
            - Must not contain spaces
            """);
        alert.getButtonTypes().setAll(ButtonType.OK);
        alert.showAndWait();
    }
}
