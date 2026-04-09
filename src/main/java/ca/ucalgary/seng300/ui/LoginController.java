package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Controls view of login screen and switches to lobby once user is authenticated.
 */
public class LoginController {

        @FXML
        private VBox loginRoot;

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
        private Hyperlink signupLink;

        @FXML
        private Text usernameStatus;

        @FXML
        private TextField usernameField;

        //private final PlatformCore platformCore = MainApp.getPlatformCore();

        /**
         * Toggle password visibility as the checkbox is checked off or not.
         */
        public void togglePassword() {
                if (showPasswordCheckbox.isSelected()) {
                        passwordVisible.setText(passwordField.getText());
                        passwordVisible.setVisible(true);
                        passwordField.setVisible(false);
                        showPasswordCheckbox.setText("Hide");
                } else {
                        passwordField.setText(passwordVisible.getText());
                        passwordField.setVisible(true);
                        passwordVisible.setVisible(false);
                        showPasswordCheckbox.setText("Show");
                }
        }

        ClientNetworkingBus Client = MainApp.getNetworkingClient();

        /**
         * Handles clicking login button. Authenticates user using provided username and password. Navigate to lobby on success.
         *
         * @param event action triggered by login button
         */
        public void login(ActionEvent event) throws IOException, InterruptedException {
                String username = usernameField.getText();
                String password;
                if (passwordField.isVisible()) {
                        password = passwordField.getText();
                } else {
                        password = passwordVisible.getText();
                }

                if (!Client.authenticate(username,password)) {
                        usernameStatus.setVisible(true);
                        usernameStatus.setText("Invalid credentials");
                }
                else { // login success, switch to lobby
                        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                        try {
                                FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                                        "Resource not found: /ca.ucalgary.seng300/Lobby.fxml")
                                );
                                Scene scene = new Scene(fxmlLoader.load(), 1150, 900);
                                scene.setFill(Color.web("#0a0a0a"));
                                stage.setTitle("Lobby");
                                stage.setScene(scene);
                                stage.setWidth(1150);
                                stage.setHeight(900);
                                stage.setMinWidth(1150);
                                stage.setMinHeight(900);
                                stage.setResizable(false);
                                stage.show();

                                // KAITLYN'S ADDITIONS
                                // Get LobbyUIController instance to get the players username they entered and pass it to lobby
                                LobbyUIController lobbyController = fxmlLoader.getController();

                                Player player = PlayerDataStore.findPlayerByUsername(username);

                                lobbyController.setCurrentPlayer(player);

                                // Set player online status to true
                                player.setStatus(true);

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
        public void switchToSignup(ActionEvent event) {
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                try {
                        FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Signup.fxml"),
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
                showPasswordCheckbox.setSelected(false);
                showPasswordCheckbox.setText("Show");
                Platform.runLater(() -> loginRoot.requestFocus());
        }

}
