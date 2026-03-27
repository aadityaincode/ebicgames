package ca.ucalgary.seng300.app;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.Matchmaking;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Login.fxml"),
                        "Resource not found: /ca.ucalgary.seng300/Login.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle("Login");
            stage.setScene(scene);
            stage.show();
            Matchmaking.matchmakingLoop(); // Initialize matchmaking
            AuthenticationService.updateRegisteredPlayers(); // Create registered players list
        } catch (IOException e) {
            System.err.println("Failed to input: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("Unable to start matchmaking cycle: " + e.getMessage());
        }
    }

    public static void main(String[] args) {launch(args);}

}
