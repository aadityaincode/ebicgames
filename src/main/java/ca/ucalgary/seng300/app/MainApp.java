package ca.ucalgary.seng300.app;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    static ClientNetworkingBus NetworkingClient = new ClientNetworkingBus();

    public static ClientNetworkingBus getNetworkingClient() {
        return NetworkingClient;
    }
    public static Player CurrentPlayer;
    public static Player getCurrentPlayer() { return CurrentPlayer; }

    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Login.fxml"),
                        "Resource not found: /ca.ucalgary.seng300/Login.fxml")
            );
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

    public static void main(String[] args) {launch(args);}

}
