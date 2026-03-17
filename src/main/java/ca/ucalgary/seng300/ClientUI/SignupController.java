package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;

import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class SignupController {

    @FXML
    private Text passwordStatus;

    @FXML
    private TextField passwordField;

    @FXML
    private Text signinLink;

    @FXML
    private Button signupButton;

    @FXML
    private Text usernameStatus;

    @FXML
    private TextField usernameField;

    /**
     * Handles clicking sign up button. Registers a user by verifying provided username and password. Navigate to lobby on success.
     *
     * @param event action triggered by sign up button
     */
    public void signup(ActionEvent event) {
        String user = usernameField.getText(); // get user from database (change to whatever User class core implements)
        if (!user.isEmpty()) { // check if user is already registered
            usernameStatus.setText("Username already exists");
            usernameStatus.setVisible(true);
        }
//        else if () {
//            whatever logic for checking if password is valid or not
//        }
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
    }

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

    @FXML
    public void initialize() {
        usernameStatus.setVisible(false);
        passwordStatus.setVisible(false);
    }
}
