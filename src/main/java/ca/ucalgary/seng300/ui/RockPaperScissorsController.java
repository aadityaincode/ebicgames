package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.GameStateUpdate;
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

    private PlatformCore platformCore;
    private String sessionId;
    private RPSGameState gameState;
    private RPSGameEngine gameEngine;
    private Player[] players;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Sets up the background colour, initializes the game engine and state,
     * registers click listeners on the move images, and resets the UI
     * to its default starting state.
     */

    // set background colour to black
    @FXML
    public void initialize() {
        background.setStyle("-fx-background-color: #0a0a0a;");

        // Initialize platform variables
        platformCore = MainApp.getPlatformCore();
        sessionId = platformCore.getMatchmakingLastRoomId("RPS");
        gameState = (RPSGameState) platformCore.getSessionState(sessionId);
        gameEngine = (RPSGameEngine) platformCore.getSessionEngine(sessionId);
        players = platformCore.getSessionPlayers(sessionId);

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
        submitChoiceButton.setDisable(false);
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
     */

    @FXML
    public void handleSubmitChoice() throws IOException {
        if (playerSelection.isEmpty()) {
            System.out.println("Please select Rock, Paper, or Scissors first!");
            return;
        }

        // Check if second player has moved
        if (isPlayer1Turn) {
            player1Choice = playerSelection;
            playerSelection = "";
            isPlayer1Turn = false;
            submitChoiceButton.setDisable(true);
            resultLabel.setVisible(false);
            updateTurnDisplay();
        }
        else {
            String player2Choice = playerSelection;
            playerSelection = "";

            // Determine player ID
//            RPSGameEngine TEMPORARY_ENGINE = (RPSGameEngine) platformCore.getSessionEngine(sessionId);
//            RPSGameState TEMPORARY_STATE = (RPSGameState) TEMPORARY_ENGINE.applyMove(player1Choice + "," + player2Choice, gameState);
//            String playerId = null;

            // Update the player ID to the winner of the game. Otherwise, set it to player 1 to be ignored by GameSessionManager
            String playerId = String.valueOf(players[0].getPlayerId()); // TODO DELETE
            GameStateUpdate updatedState = platformCore.submitMove(sessionId, playerId, player1Choice + "," + player2Choice);


            if (updatedState.status.equals("MOVE_APPLIED")) {
                gameState = (RPSGameState) updatedState.payload;
            }


            /*
            RPSGameEngine checkingEngine = (RPSGameEngine) platformCore.getSessionEngine(sessionId);
            RPSGameState checkingState = (RPSGameState) checkingEngine.applyMove(player1Choice + "," + player2Choice, gameState);
            String playerId = String.valueOf(players[0].getPlayerId());

            // If there is a winner, return the winner ID and GameSessionManager will update their MMR. Otherwise, it will not do anything no matter the ID
            if (checkingEngine.evaluateEnd(checkingState)) {
                playerId = checkingState.getWinnerId();
            }
            platformCore.submitMove(sessionId, playerId, player1Choice + "," + player2Choice);
            */

            // Update client screen
            showMoveDisplays(player1Choice, player2Choice);
            updateScoreDisplay();
            showRoundResult(gameState.getWinnerId());
            scheduleNextRoundOrEnd();
        }
    }

    /**
     * Evaluates the round using both players' moves.
     * Updates the game state, corrects win counts, checks for a match winner,
     * and triggers appropriate UI updates.
     */

    private void evaluateRound(String p1Move, String p2Move) throws IOException {
//        if (gameEngine.validateMove(p1Move + "," + p2Move, gameState)) {
//            gameState = (RPSGameState) gameEngine.applyMove(p1Move + "," + p2Move, gameState);
//
//            // Check if a winner has been declared after both players play
//            if (gameEngine.evaluateEnd(gameState)) {
//                platformCore.submitMove();
//            }
//        }

//        int[] winsBefore = gameState.getWins().clone();
//        gameState = (RPSGameState) gameEngine.applyMove(p1Move + "," + p2Move, gameState);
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
    }

    /**
     * Determines the winner of a single round based on standard RPS rules.
     * @return The player ID of the round winner, or null if it's a draw.
     */

    private String determineRoundWinner(String p1Move, String p2Move) {
        if (p1Move.equals(p2Move)) {
            return null;
        }

        boolean p1Wins = (p1Move.equals("Rock") && p2Move.equals("Scissors"))
                || (p1Move.equals("Paper") && p2Move.equals("Rock"))
                || (p1Move.equals("Scissors") && p2Move.equals("Paper"));

        return p1Wins ? gameState.getPlayer1Id() : gameState.getPlayer2Id();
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
        int[] wins = gameState.getWins();
        player1ScoreLabel.setText(String.valueOf(wins[0]));
        player2ScoreLabel.setText(String.valueOf(wins[1]));
    }

    /**
     * Displays the result of the completed round in the result label,
     * including the current cumulative score.
     */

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

    /**
     * Checks whether the match has ended after a round.
     * If a winner exists, locks the UI and displays the final result.
     * Otherwise, waits 2 seconds before resetting for the next round.
     */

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