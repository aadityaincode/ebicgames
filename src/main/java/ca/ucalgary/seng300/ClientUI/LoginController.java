package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import javafx.event.ActionEvent;

import javafx.scene.input.MouseEvent;
import java.io.IOException;
import java.util.Objects;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;

/**
 * Controls view of login screen and switches to lobby once user is authenticated.
 */
public class LoginController {

        @FXML
        private Button loginButton;

        @FXML
        private TextField passwordField;

        @FXML
        private Text passwordStatus;

        @FXML
        private TextField passwordVisible;

        @FXML
        private CheckBox showPasswordCheckbox;

        @FXML
        private Text signupLink;

        @FXML
        private Text usernameStatus;

        @FXML
        private TextField usernameField;

//        uncomment after merge
//        PlatformCore platformCore = new PlatformCore();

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
         * Handles clicking login button. Authenticates user using provided username and password. Navigate to lobby on success.
         *
         * @param event action triggered by login button
         */
        public void login(ActionEvent event) {
                String username = usernameField.getText();
                String password;
                if (passwordField.isVisible()) {
                        password = passwordField.getText();
                } else {
                        password = passwordVisible.getText();
                }

                if (username.isBlank() || password.isBlank()) { // stub
                        usernameStatus.setVisible(true);
                        usernameStatus.setText("Invalid credentials");
                }
//                uncomment after merge
//                if (!platformCore.authenticate(username,password)) {
//                        usernameStatus.setVisible(true);
//                        usernameStatus.setText("Invalid credentials");
//                }
                else { // login success, switch to lobby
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
                //TODO: pass authenticated player to lobby controller
        }

        /**
         * Handles clicking the sign up text. Switches to signup screen.
         *
         * @param event action triggered by sign up text
         */
        public void switchToSignup(MouseEvent event) {
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                try {
                        FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/Signup.fxml"),
                                "Resource not found: /ca.ucalgary.seng300/Signup.fxml")
                        );
                        Scene scene = new Scene(fxmlLoader.load(), 900, 600);
                        stage.setTitle("Signup");
                        stage.setScene(scene);
                        stage.show();
                } catch (IOException e) {
                        System.err.println("Failed to load signup UI: " + e.getMessage());
                }
        }

        /**
         * Initializes login screen by hiding all status labels.
         */
        @FXML
        public void initialize() {
                usernameStatus.setVisible(false);
                passwordStatus.setVisible(false);
                passwordVisible.setVisible(false);
        }

}
