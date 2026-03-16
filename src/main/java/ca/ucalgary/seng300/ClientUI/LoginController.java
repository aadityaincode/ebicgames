package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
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

public class LoginController {

        @FXML
        private Button loginButton;

        @FXML
        private Text passwordStatus;

        @FXML
        private TextField passwordField;

        @FXML
        private Text signupLink;

        @FXML
        private Text usernameStatus;

        @FXML
        private TextField usernameField;

        public void login(ActionEvent event) {
                String user = usernameField.getText(); // get user from database (change to whatever User class core implements)
                if (user.isEmpty()) { // check if user is registered
                        usernameStatus.setText("Username not found");
                        usernameStatus.setVisible(true);
                }
//                else if (!user.checkPassword(passwordField.getText())) { or whatever logic for checking if password matches
//                      usernameStatus.setText("Incorrect password");
//                      usernameStatus.setVisible(true);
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
        }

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

        @FXML
        public void initialize() {
                usernameStatus.setVisible(false);
                passwordStatus.setVisible(false);
        }

}
