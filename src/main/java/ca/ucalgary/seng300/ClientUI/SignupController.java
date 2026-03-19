package ca.ucalgary.seng300.ClientUI;

import java.io.IOException;
import java.util.Objects;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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
        passwordStatus.setVisible(false);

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
            passwordStatus.setVisible(true);
            passwordStatus.setText("Passwords do not match");
            return;
        }

        switchToLogin(event);
    }

    /**
     * Handles clicking the log in text. Switches to login screen.
     *
     * @param event action triggered by log in text
     */
    public void switchToLogin(ActionEvent event) {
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
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.isVisible() ? passwordField.getText() : passwordVisible.getText();
        String retypePassword = retypePasswordField.isVisible() ? retypePasswordField.getText() : retypePasswordVisible.getText();

        boolean isReady = !username.isEmpty()
                && password != null && !password.isBlank()
                && retypePassword != null && !retypePassword.isBlank();

        signupButton.setDisable(!isReady);
    }
}
