package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Objects;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import javax.swing.text.html.ImageView;

public class RockPaperScissorsController {

    @FXML
    private Button quitGameButton;

    @FXML
    private AnchorPane background;

    @FXML
    private Button sumbitChoiceButton;

    @FXML
    private CheckBox OpponentIsReady;

    @FXML
    private ImageView rockImage;

    @FXML
    private ImageView paperImage;

    @FXML
    private ImageView scissorImage;

    @FXML
    private ImageView playersPoints;

    @FXML
    private ImageView opponentsPoints;


    // set background colour to black
    @FXML
    public void initialize(){
        background.setStyle("-fx-background-color: #0a0a0a;");
    }

    public void switchToMainScreen(ActionEvent event){
        Stage stage = (Stage) quitGameButton.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                    "Resource not found: /ca.ucalgary.seng300/Lobby.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
            scene.setFill(Color.web("#0a0a0a"));
            stage.setTitle("Lobby");
            stage.setScene(scene);
            stage.setMinWidth(1280);
            stage.setMinHeight(800);
            stage.setResizable(true);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to quit game: " + e.getMessage());
        }
    }

    public void updatePlayerPoints(){
        // TODO: add when player wins, update points
    }

}