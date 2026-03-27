package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.RPSGameEngine;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;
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
    private Rectangle rockRect;

    @FXML
    private ImageView paperImage;

    @FXML
    private Rectangle paperRect;

    @FXML
    private ImageView scissorImage;

    @FXML
    private Rectangle scissorRect;

    @FXML
    private ImageView playerChoiceDisplay;

    @FXML
    private ImageView opponentChoiceDisplay;

    private String playerSelection = "";
    private String player1Choice = "";
    private boolean isPlayer1Turn = true;

    private Player localPlayer;
    private RPSGameEngine currentEngine;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Sets up the background colour, initializes the game engine and state,
     * registers click listeners on the move images, and resets the UI
     * to its default starting state.
     */

    // set background colour to black
    @FXML
    public void initialize() throws IOException {
        background.setStyle("-fx-background-color: #0a0a0a;");

        localPlayer = PlayerDataStore.findPlayerByPlayerId(1); // TODO: UPDATE TO ACTUAL PLAYER
        //currentEngine = (RPSGameEngine) GameSessionManager.findActiveGameEngine(localPlayer);

//        players = new Player[]{new Player(1), new Player(2)};
//        engine = new RPSGameEngine();
//        gameState = (RPSGameState) engine.createInitialState(players);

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
     * Records the player's selected move and enables the submit button.
     * Called when a player clicks one of the Rock, Paper, or Scissors images.
     */

    private void selectMove(String move) {
        this.playerSelection = move;
        if (move.equals("Rock")) {
            rockRect.setStroke(Color.web("#a78bfa"));
            paperRect.setStroke(Color.web("#d3ffde"));
            scissorRect.setStroke(Color.web("#d3ffde"));
        } else if (move.equals("Paper")) {
            rockRect.setStroke(Color.web("#d3ffde"));
            paperRect.setStroke(Color.web("#a78bfa"));
            scissorRect.setStroke(Color.web("#d3ffde"));
        } else if (move.equals("Scissors")) {
            rockRect.setStroke(Color.web("#d3ffde"));
            paperRect.setStroke(Color.web("#d3ffde"));
            scissorRect.setStroke(Color.web("#a78bfa"));
        } else {
            rockRect.setStroke(Color.web("#d3ffde"));
            paperRect.setStroke(Color.web("#d3ffde"));
            scissorRect.setStroke(Color.web("#d3ffde"));
        }
        submitChoiceButton.setDisable(false);
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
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

    /**
     * Evaluates the round using both players' moves.
     * Updates the game state, corrects win counts, checks for a match winner,
     * and triggers appropriate UI updates.
     */

    private void evaluateRound(String p1Move, String p2Move) {
        //GameStateUpdate newState = currentEngine.submitMove(p1Move + "," + p2Move);
        //showMoveDisplays(p1Move, p2Move);

        // TODO: this isn't working
        // Do we assume that each player gets their own screen/controller?
        // Do we create a win/lose screen for each player?




//        int[] winsBefore = gameState.getWins().clone();
//        gameState = (RPSGameState) engine.applyMove(p1Move + "," + p2Move, gameState);
//
//        String roundWinner = determineRoundWinner(p1Move, p2Move);
//        int[] correctedWins = winsBefore.clone();
//        if (players[0] != null && String.valueOf(players[0].getPlayerId()).equals(roundWinner)) {
//            correctedWins[0]++;
//        } else if (players[1] != null && String.valueOf(players[1].getPlayerId()).equals(roundWinner)) {
//            correctedWins[1]++;
//        }
//        gameState.setWins(correctedWins);
//
//        if (correctedWins[0] >= 2) {
//            gameState.setWinnerId(gameState.getPlayer1Id());
//        } else if (correctedWins[1] >= 2) {
//            gameState.setWinnerId(gameState.getPlayer2Id());
//        } else {
//            gameState.setWinnerId(null);
//        }
//
//        showMoveDisplays(p1Move, p2Move);
//        updateScoreDisplay();
//        showRoundResult(roundWinner);
//        scheduleNextRoundOrEnd();
        // TODO: make this platform-sided via game engine
    }

    /**
     * Updates the choice display ImageViews to show both players' moves
     * after a round is evaluated.
     */

    private void showMoveDisplays(String p1Move, String p2Move) {
        playerChoiceDisplay.setImage(getImageForMove(p1Move));
        opponentChoiceDisplay.setImage(getImageForMove(p2Move));
    }

    /**
     * Returns the corresponding Image for a given move string
     * by reusing the image already loaded into the move selection ImageViews.
     * @return The Image associated with that move, or null if unrecognised.
     */

    private Image getImageForMove(String move) {
        return switch (move) {
            case "Rock" -> rockImage.getImage();
            case "Paper" -> paperImage.getImage();
            case "Scissors" -> scissorImage.getImage();
            default -> null;
        };
    }

    /**
     * Updates the turn label to indicate which player should make their move.
     */

    private void updateTurnDisplay() {
        if (isPlayer1Turn) {
            currentTurnLabel.setText("Player 1 - Choose your move");
        } else {
            currentTurnLabel.setText("Player 2 - Choose your move");
        }
    }

    /**
     * Reads the current win counts from the game state and refreshes
     * both score labels accordingly.
     */

    private void updateScoreDisplay() {
//        int[] wins = currentState.getWins();
//        player1ScoreLabel.setText(String.valueOf(wins[0]));
//        player2ScoreLabel.setText(String.valueOf(wins[1]));
        // TODO: Make these local variables, not state-dependent
    }

    /**
     * Displays the result of the completed round in the result label,
     * including the current cumulative score.
     */

    private void showRoundResult(String roundWinnerId) {
//        resultLabel.setVisible(true);
//        int[] wins = gameState.getWins();
//        String resultText;
//        if (roundWinnerId == null) {
//            resultText = "Round result: Draw";
//        } else if (roundWinnerId.equals(gameState.getPlayer1Id())) {
//            resultText = "Round result: Player 1 wins";
//        } else {
//            resultText = "Round result: Player 2 wins";
//        }
//        resultLabel.setText(resultText + " | Score " + wins[0] + "-" + wins[1]);
        // TODO: pass in state to check winner
    }

    /**
     * Checks whether the match has ended after a round.
     * If a winner exists, locks the UI and displays the final result.
     * Otherwise, waits 2 seconds before resetting for the next round.
     */

    private void scheduleNextRoundOrEnd() {
//        if (gameState.getWinnerId() != null) {
//            currentTurnLabel.setText(
//                    gameState.getWinnerId().equals(gameState.getPlayer1Id())
//                            ? "Player 1 wins the match"
//                            : "Player 2 wins the match"
//            );
//            submitChoiceButton.setDisable(true);
//            rockImage.setDisable(true);
//            paperImage.setDisable(true);
//            scissorImage.setDisable(true);
//            return;
//        }
//
//        PauseTransition delay = new PauseTransition(Duration.seconds(2));
//        delay.setOnFinished(event -> resetForNextRound());
//        delay.play();
        // TODO: pass in state to check winner
    }

    /**
     * Resets all round-specific state and UI elements in preparation
     * for the next round of the match.
     */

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
     * Handles the "Quit Game" button click. Loads and transitions to the
     * main Lobby scene, replacing the current game screen.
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