package ca.ucalgary.seng300.app;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.domain.Player;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;

/**
 * Main application class used to initialize the platform
 * Note: ServerApp should be executed first in order to create the network
 * @version 1.2
 */

public class MainApp extends Application {
    public static ClientNetworkingBus NetworkingClient = new ClientNetworkingBus();
    public static Player CurrentPlayer;

    /**
     * Primary method used to start the JavaFX application
     * @param stage the primary stage for this application in which everything is initialized
     */
    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Login.fxml"), "Resource not found: /ca.ucalgary.seng300/Login.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle("Login");
            stage.setScene(scene);
            stage.setWidth(900);
            stage.setHeight(600);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load login UI: " + e.getMessage());
        }
    }
    public static void main(String[] args) { launch(args); }

    /**
     * Getter method for networking client
     * @return the current client
     */
    public static ClientNetworkingBus getNetworkingClient() {
        return NetworkingClient;
    }

    /**
     * Getter method for current player
     * @return the current player
     */
    public static Player getCurrentPlayer() {
        return CurrentPlayer;
    }
}
