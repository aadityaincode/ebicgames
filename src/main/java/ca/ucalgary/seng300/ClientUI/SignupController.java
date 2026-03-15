package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import javafx.event.ActionEvent;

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
}
