package ca.ucalgary.seng300.ClientUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class LeaderboardController {
    @FXML
    private ListView<String> leaderboardList;

    @FXML
    private Button backToLobby;

    @FXML
    public void initialize() {
        backToLobby.setOnAction(this::clickBack);
    }

    public void clickBack(ActionEvent event) {
        Stage stage = (Stage) backToLobby.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/Lobby.fxml"),
                    "Resource not found: Lobby.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle("Lobby");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load Lobby UI: " + e.getMessage());
        }
    }


}
