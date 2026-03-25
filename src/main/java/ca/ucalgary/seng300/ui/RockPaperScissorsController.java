package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Objects;
import java.util.Random;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import javafx.scene.image.ImageView;

/**
 * Controller UI for the Rock Paper Scissor game.
 * @author Jose Zea (jose.zea@ucalgary.ca)
 * @version 1.0
 */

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

    private String playerSelection = "";
    private final String[] choices = {"Rock", "Paper", "Scissors"};
    private final Random random = new Random();

    /**
     *
     */

    // set background colour to black
    @FXML
    public void initialize(){
        background.setStyle("-fx-background-color: #0a0a0a;");

        // Setup click listeners for the images
        rockImage.setOnMouseClicked(e -> selectMove("Rock"));
        paperImage.setOnMouseClicked(e -> selectMove("Paper"));
        scissorImage.setOnMouseClicked(e -> selectMove("Scissors"));
    }

    /**
     *
     */

    private void selectMove(String move) {
        this.playerSelection = move;
        // Optional: Add visual feedback (e.g., a border) to the selected ImageView here
        System.out.println("Selected: " + move);
    }

    /**
     *
     */

    @FXML
    public void handleSubmitChoice() {
        if (playerSelection.isEmpty()) {
            System.out.println("Please select Rock, Paper, or Scissors first!");
            return;
        }

        String opponentSelection = choices[random.nextInt(3)];
        OpponentIsReady.setSelected(true); // Visual indicator that CPU "acted"

        determineWinner(playerSelection, opponentSelection);
    }

    /**
     *
     */

    private void determineWinner(String player, String opponent) {
        System.out.println("You: " + player + " | Opponent: " + opponent);

        if (player.equals(opponent)) {
            System.out.println("It's a Tie!");
        } else if ((player.equals("Rock") && opponent.equals("Scissors")) ||
                (player.equals("Paper") && opponent.equals("Rock")) ||
                (player.equals("Scissors") && opponent.equals("Paper"))) {
            System.out.println("You Win!");
            updatePlayerPoints();
        } else {
            System.out.println("Opponent Wins!");
            updateOpponentPoints();
        }

        // Reset for next round
        playerSelection = "";
    }

    /**
     *
     */

    public void updatePlayerPoints() {
        // TODO: Logic to swap the playersPoints ImageView to the next "point" image
    }

    /**
     *
     */

    public void updateOpponentPoints() {
        // TODO: Logic to swap the opponentsPoints ImageView
    }

    /**
     *
     */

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

}