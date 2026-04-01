package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.lang.classfile.constantpool.LoadableConstantEntry;
import java.util.Objects;

import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.RPSGameEngine;
import ca.ucalgary.seng300.game.state.RPSGameState;
import com.sun.javafx.scene.control.GlobalMenuAdapter;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import javafx.scene.image.ImageView;

/**
 * Controller UI for the Rock Paper Scissor game.
 * @author Jose Zea (jose.zea@ucalgary.ca)
 * @version 1.1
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
    @FXML
    public void initialize() {
        background.setStyle("-fx-background-color: #0a0a0a;");

        // Access the shared platformcore
        platformCore = MainApp.getPlatformCore();

        // restore the most recent RPS session if none was injected yet
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = platformCore.getMatchmakingLastRoomId("RPS");
        }
        loadSession();

        // Setup click listeners for the images
        rockImage.setOnMouseClicked(e -> selectMove("Rock"));
        paperImage.setOnMouseClicked(e -> selectMove("Paper"));
        scissorImage.setOnMouseClicked(e -> selectMove("Scissors"));

        submitChoiceButton.setDisable(true);
        resultLabel.setVisible(false);
        playerChoiceDisplay.setImage(null);
        opponentChoiceDisplay.setImage(null);

        // Refresh score and turn labels if a session was restored
        if(gameState != null) {
            updateScoreDisplay();
            updateTurnDisplay();
        }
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

            // The player ID that is selected does not matter; moves are applied at the same time
            String playerId = gameEngine.getNextPlayerId(gameState);
            GameStateUpdate currentState = platformCore.submitMove(sessionId, playerId, player1Choice + "," + player2Choice);
            if (currentState.status.equals("MOVE_APPLIED")) {
                gameState = (RPSGameState) currentState.payload;
            }

            // Update client screen
            showMoveDisplays(player1Choice, player2Choice);
            updateScoreDisplay();
            showRoundResult(player1Choice, player2Choice);
            scheduleNextRoundOrEnd();
        }
    }

    /**
     * Allows the lobby to reopen a Rock Paper Scissors session
     * @param sessionId the session to restore
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
        // reacquire platformcore if the controller was freshly loaded
        if (platformCore == null) {
            platformCore = MainApp.getPlatformCore();
        }
        loadSession();
        // refresh the visible game UI for the resumed match
        if (gameState != null) {
            updateScoreDisplay();
            updateTurnDisplay();
            resultLabel.setVisible(false);
            submitChoiceButton.setDisable(true);
        }
    }

    /**
     * Reloads the current Rock Paper Scissors session from PlatformCore
     */
    private void loadSession() {
        // Stop if the session id is invaild
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        // Reload the saved game state, engine, and players
        gameState = (RPSGameState) platformCore.getSessionState(sessionId);
        gameEngine = (RPSGameEngine) platformCore.getSessionEngine(sessionId);
        players = platformCore.getSessionPlayers(sessionId);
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
     * Displays the result of the completed round in the result label,
     * including the current cumulative score.
     */
    private void showRoundResult(String p1Move, String p2Move) {
        int[] wins = gameState.getWins();
        String resultText = "";
        resultLabel.setVisible(true);

        // Check which player won the current round
        if (determineRoundWinner(p1Move, p2Move) == null) {
            resultText = "Round result: Draw";
        }
        else if (determineRoundWinner(p1Move, p2Move).equals(gameState.getPlayer1Id())) {
            resultText = "Round result: Player 1 wins";
        }
        else if (determineRoundWinner(p1Move, p2Move).equals(gameState.getPlayer2Id())) {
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

            // Create exit screen
            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(event -> switchToWinnerScreen());
            delay.play();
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
     * Returns true only when the current match is still unfinished
     * @return true if the session can still be resumed
     */
    private boolean isGameUnfinished() {
        return gameState != null && gameState.getWinnerId() == null;
    }

    /**
     * Returns the player to the lobby and optionally shows the resume popup
     * @param showResumePopup true when quitting before the match ends
     */
    private void returnToLobby(boolean showResumePopup) {
        Stage stage = (Stage) quitGameButton.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    Objects.requireNonNull(
                            getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                            "Resource not found: /ca.ucalgary.seng300/Lobby.fxml"
                    )
            );
            // Load the lobby scene back into the current stage
            Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
            scene.setFill(Color.web("#0a0a0a"));
            stage.setTitle("Lobby");
            stage.setScene(scene);
            stage.setMinWidth(1280);
            stage.setMinHeight(800);
            stage.setResizable(true);
            stage.show();
            LobbyUIController lobbyController = fxmlLoader.getController();

            // Show the popup only if the player left an unfinished match
            if (showResumePopup && isGameUnfinished()) {
                lobbyController.showTurnPopup(sessionId);
            }
        } catch (IOException e) {
            System.err.println("Failed to quit game: " + e.getMessage());
        }
    }

    /**
     * Display game result: player 1 wins, player 2 wins, or game tied
     */
    public void switchToWinnerScreen() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        String displayText;
        String displayColour;
        AnchorPane root = new AnchorPane();
        root.setPrefSize(900, 700);
        root.setStyle("-fx-background-color: #0a0a0a;");

        if (gameState.getWinnerId().equals(String.valueOf(players[0].getPlayerId()))) {
            displayText = "Player 1 Wins!";
            displayColour = "#28c840";
        } else if (gameState.getWinnerId().equals(String.valueOf(players[1].getPlayerId()))) {
            displayText = "Player 2 Wins!";
            displayColour = "#a78bfa";
        } else {
            displayText = "Game Tied!";
            displayColour = "#a78bfa";
        }

        Label title = new Label(displayText);
        title.setLayoutX(0);
        title.setLayoutY(200);
        title.setPrefWidth(900);
        title.setAlignment(Pos.CENTER);
        title.setTextFill(Color.web(displayColour));
        title.setFont(Font.font("Silom", 70));

        Button returnToLobbyBtn = new Button("Return to lobby");
        returnToLobbyBtn.setLayoutX(350);
        returnToLobbyBtn.setLayoutY(450);
        returnToLobbyBtn.setPrefSize(200, 60);
        returnToLobbyBtn.setStyle("-fx-background-color: #a78bfa;" +"-fx-text-fill: white;" +"-fx-font-size: 18px;");
        returnToLobbyBtn.setOnAction(e-> {popup.close();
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
            } catch (IOException ex) {
                System.err.println("Failed to quit game: " + ex.getMessage());
            }
        });
        root.getChildren().addAll(title, returnToLobbyBtn);
        Scene scene = new Scene(root);
        popup.setScene(scene);
        popup.show();
    }

    /**
     * Handles the in game quit button by returning the player to the lobby
     * A resume popup is shown only when the match is not done
     * @param event action triggered by the Quit button
     */
    public void switchToMainScreen(ActionEvent event) {
        returnToLobby(true);
    }
}