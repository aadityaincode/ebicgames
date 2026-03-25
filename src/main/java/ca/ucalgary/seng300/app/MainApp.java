package ca.ucalgary.seng300.app;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.core.PlatformCore;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static final PlatformCore PLATFORM_CORE = new PlatformCore();

    public static PlatformCore getPlatformCore() {
        return PLATFORM_CORE;
    }

    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/RockPaperScissors.fxml"),
                        "Resource not found: /ca.ucalgary.seng300/RockPaperScissors.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle("Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load login UI: " + e.getMessage());
        }
    }

    public static void main(String[] args) {launch(args);}

}
