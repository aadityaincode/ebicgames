package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.RPSGameEngine;
import ca.ucalgary.seng300.game.state.RPSGameState;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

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
    private Button submitChoiceButton;

    @FXML
    private Label currentTurnLabel;

    @FXML
    private Label resultLabel;

    @FXML
    private Label player1ScoreLabel;

    @FXML
    private Label player2ScoreLabel;

    @FXML
    private ImageView rockImage;

    @FXML
    private ImageView paperImage;

    @FXML
    private ImageView scissorImage;

    @FXML
    private ImageView playerChoiceDisplay;

    @FXML
    private ImageView opponentChoiceDisplay;

    private String playerSelection = "";
    private String player1Choice = "";
    private boolean isPlayer1Turn = true;

    private RPSGameEngine engine;
    private RPSGameState gameState;
    private Player[] players;

    /**
     *
     */

    // set background colour to black
    @FXML
    public void initialize() {
        background.setStyle("-fx-background-color: #0a0a0a;");
        players = new Player[]{new Player(1), new Player(2)};
        engine = new RPSGameEngine();
        gameState = (RPSGameState) engine.createInitialState(players);

        // Setup click listeners for the images
        rockImage.setOnMouseClicked(e -> selectMove("Rock"));
        paperImage.setOnMouseClicked(e -> selectMove("Paper"));
        scissorImage.setOnMouseClicked(e -> selectMove("Scissors"));

        submitChoiceButton.setDisable(true);
        resultLabel.setVisible(false);
        playerChoiceDisplay.setImage(null);
        opponentChoiceDisplay.setImage(null);
        updateScoreDisplay();
        updateTurnDisplay();
    }

    /**
     *
     */

    private void selectMove(String move) {
        this.playerSelection = move;
        submitChoiceButton.setDisable(false);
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

        if (isPlayer1Turn) {
            player1Choice = playerSelection;
            playerSelection = "";
            isPlayer1Turn = false;
            submitChoiceButton.setDisable(true);
            resultLabel.setVisible(false);
            updateTurnDisplay();
            return;
        }

        String player2Choice = playerSelection;
        playerSelection = "";
        evaluateRound(player1Choice, player2Choice);
    }

    private void evaluateRound(String p1Move, String p2Move) {
        int[] winsBefore = gameState.getWins().clone();
        gameState = (RPSGameState) engine.applyMove(p1Move + "," + p2Move, gameState);

        String roundWinner = determineRoundWinner(p1Move, p2Move);
        int[] correctedWins = winsBefore.clone();
        if (players[0] != null && String.valueOf(players[0].getPlayerId()).equals(roundWinner)) {
            correctedWins[0]++;
        } else if (players[1] != null && String.valueOf(players[1].getPlayerId()).equals(roundWinner)) {
            correctedWins[1]++;
        }
        gameState.setWins(correctedWins);

        if (correctedWins[0] >= 2) {
            gameState.setWinnerId(gameState.getPlayer1Id());
        } else if (correctedWins[1] >= 2) {
            gameState.setWinnerId(gameState.getPlayer2Id());
        } else {
            gameState.setWinnerId(null);
        }

        showMoveDisplays(p1Move, p2Move);
        updateScoreDisplay();
        showRoundResult(roundWinner);
        scheduleNextRoundOrEnd();
    }

    private String determineRoundWinner(String p1Move, String p2Move) {
        if (p1Move.equals(p2Move)) {
            return null;
        }

        boolean p1Wins = (p1Move.equals("Rock") && p2Move.equals("Scissors"))
                || (p1Move.equals("Paper") && p2Move.equals("Rock"))
                || (p1Move.equals("Scissors") && p2Move.equals("Paper"));

        return p1Wins ? gameState.getPlayer1Id() : gameState.getPlayer2Id();
    }

    private void showMoveDisplays(String p1Move, String p2Move) {
        playerChoiceDisplay.setImage(getImageForMove(p1Move));
        opponentChoiceDisplay.setImage(getImageForMove(p2Move));
    }

    private Image getImageForMove(String move) {
        return switch (move) {
            case "Rock" -> rockImage.getImage();
            case "Paper" -> paperImage.getImage();
            case "Scissors" -> scissorImage.getImage();
            default -> null;
        };
    }

    private void updateTurnDisplay() {
        if (isPlayer1Turn) {
            currentTurnLabel.setText("Player 1 - Choose your move");
        } else {
            currentTurnLabel.setText("Player 2 - Choose your move");
        }
    }

    private void updateScoreDisplay() {
        int[] wins = gameState.getWins();
        player1ScoreLabel.setText(String.valueOf(wins[0]));
        player2ScoreLabel.setText(String.valueOf(wins[1]));
    }

    private void showRoundResult(String roundWinnerId) {
        resultLabel.setVisible(true);
        int[] wins = gameState.getWins();
        String resultText;
        if (roundWinnerId == null) {
            resultText = "Round result: Draw";
        } else if (roundWinnerId.equals(gameState.getPlayer1Id())) {
            resultText = "Round result: Player 1 wins";
        } else {
            resultText = "Round result: Player 2 wins";
        }
        resultLabel.setText(resultText + " | Score " + wins[0] + "-" + wins[1]);
    }

    private void scheduleNextRoundOrEnd() {
        if (gameState.getWinnerId() != null) {
            currentTurnLabel.setText(
                    gameState.getWinnerId().equals(gameState.getPlayer1Id())
                            ? "Player 1 wins the match"
                            : "Player 2 wins the match"
            );
            submitChoiceButton.setDisable(true);
            rockImage.setDisable(true);
            paperImage.setDisable(true);
            scissorImage.setDisable(true);
            return;
        }

        PauseTransition delay = new PauseTransition(Duration.seconds(2));
        delay.setOnFinished(event -> resetForNextRound());
        delay.play();
    }

    private void resetForNextRound() {
        player1Choice = "";
        playerSelection = "";
        isPlayer1Turn = true;
        submitChoiceButton.setDisable(true);
        resultLabel.setVisible(false);
        playerChoiceDisplay.setImage(null);
        opponentChoiceDisplay.setImage(null);
        rockImage.setDisable(false);
        paperImage.setDisable(false);
        scissorImage.setDisable(false);
        updateTurnDisplay();
    }

    /**
     *
     */

    public void switchToMainScreen(ActionEvent event) {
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