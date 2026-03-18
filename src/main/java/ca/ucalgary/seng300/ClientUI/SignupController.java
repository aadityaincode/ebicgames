package ca.ucalgary.seng300.ClientUI;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.MainApp;
import ca.ucalgary.seng300.PlatformCore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Controls view of signup screen and switches to lobby once user is registered.
 */
public class SignupController {

    @FXML
    private PasswordField passwordField;

    @FXML
    private Text passwordStatus;

    @FXML
    private TextField passwordVisible;

    @FXML
    private CheckBox showPasswordCheckbox;

    @FXML
    private Text loginLink;

    @FXML
    private Button signupButton;

    @FXML
    private Text usernameStatus;

    @FXML
    private TextField usernameField;

    private final PlatformCore platformCore = MainApp.getPlatformCore();

    /**
     * Toggle password visibility as the checkbox is checked off or not.
     */
    public void togglePassword() {
        if (showPasswordCheckbox.isSelected()) {
            passwordVisible.setText(passwordField.getText());
            passwordVisible.setVisible(true);
            passwordField.setVisible(false);
        } else {
            passwordField.setText(passwordVisible.getText());
            passwordField.setVisible(true);
            passwordVisible.setVisible(false);
        }
    }

    /**
     * Handles clicking sign up button. Registers a user by verifying provided username and password. Navigate to lobby on success.
     *
     * @param event action triggered by sign up button
     */
    public void signup(ActionEvent event) {
        String username = usernameField.getText();
        String password;
        if (passwordField.isVisible()) {
            password = passwordField.getText();
        } else {
            password = passwordVisible.getText();
        }

        String registerResult = platformCore.register(username, password);

        if (Objects.equals(registerResult, "InvalidInput")) {
            usernameStatus.setVisible(true);
            usernameStatus.setText("Username and password required");
        }
        else if (Objects.equals(registerResult, "RegistrationFailed")) {
            usernameStatus.setVisible(true);
            usernameStatus.setText("<specific username/password requirements>");
        }
        //TODO: ask core about returning different status strings????
        //    - Invalid password
        //    - Invalid username
        //    - User already exists
        //    - Username and password can’t be blank
        else { // signup success, switch to lobby
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/Lobby.fxml"),
                        "Resource not found: /ca.ucalgary.seng300/Lobby.fxml")
                );
                Scene scene = new Scene(fxmlLoader.load(), 900, 600);
                stage.setTitle("Lobby");
                stage.setScene(scene);
                stage.show();
            } catch (IOException e) {
                System.err.println("Failed to load lobby UI: " + e.getMessage());
            }
        }
        //TODO: pass registered player to lobby controller
    }

    /**
     * Handles clicking the log in text. Switches to login screen.
     *
     * @param event action triggered by log in text
     */
    public void switchToLogin(MouseEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/Login.fxml"),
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
    }
}
