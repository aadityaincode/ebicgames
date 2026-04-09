package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.RPSGameEngine;
import ca.ucalgary.seng300.game.state.RPSGameState;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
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
import javafx.scene.text.Text;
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
    private Text player1Name;

    @FXML
    private Text player2Name;

    @FXML
    private ImageView player1ChoiceDisplay;

    @FXML
    private ImageView player2ChoiceDisplay;

    @FXML
    private ImageView rockImage;

    @FXML
    private ImageView paperImage;

    @FXML
    private ImageView scissorImage;

    private ScheduledExecutorService scheduler;
    private String currentMoveSelection;

    private ClientNetworkingBus client;
    private Player player;
    private Player playerOpponent;
    private String sessionId;
    private String sessionPlayers;
    private int lastMessageCount = 0;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Sets up the background colour, initializes the game engine and state,
     * registers click listeners on the move images, and resets the UI
     * to its default starting state.
     */
    @FXML
    public void initialize() throws IOException {
        background.setStyle("-fx-background-color: #0a0a0a;");
        submitChoiceButton.setDisable(true);
        resultLabel.setVisible(false);
        player1ChoiceDisplay.setImage(null);
        player2ChoiceDisplay.setImage(null);

        // Initialize platform variables
        client = MainApp.getNetworkingClient();
        player = MainApp.getCurrentPlayer();
        sessionId = client.GetSessionID(player.getPlayerId());
        sessionPlayers = client.GetPlayers(sessionId);
        String[] sessionPlayerTable = sessionPlayers.split(",");

        // Determine opponent player
        Player player1 = PlayerDataStore.findPlayerByPlayerId(Integer.parseInt(sessionPlayerTable[0]));
        Player player2 = PlayerDataStore.findPlayerByPlayerId(Integer.parseInt(sessionPlayerTable[1]));

        if (String.valueOf(player.getPlayerId()).equals(sessionPlayerTable[0])) {
            playerOpponent = player2;
        }
        else {
            playerOpponent = player1;
        }

        // Display both players vs each other
        player1Name.setText(player1.getUsername());
        player2Name.setText(player2.getUsername());

        // Create a new scheduler for this game session
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        scheduler = Executors.newSingleThreadScheduledExecutor();

        // Setup click listeners for the images
        rockImage.setOnMouseClicked(e -> selectMove("Rock"));
        paperImage.setOnMouseClicked(e -> selectMove("Paper"));
        scissorImage.setOnMouseClicked(e -> selectMove("Scissors"));

        // Initialize client screen
        resetForNextRound();
        startClientLoop();
    }

    /**
     * Loop through turns and winners every second. Update turns, board, and the winner
     */
    private void startClientLoop() {
        scheduler.scheduleAtFixedRate(() -> {
            String currentTurn = client.GetCurrentTurn(sessionId);
            String currentMoves = client.GetState(sessionId);
            String currentWinner = client.GetWinnerID(sessionId);
            Platform.runLater(() -> {
                updateTurnDisplay(currentTurn);
                updateScoreDisplay(currentMoves);
                scheduleNextRoundOrEnd(currentWinner);
            });
        }, 0, 100, TimeUnit.MILLISECONDS); // Loop every 0.1 seconds
    }

    /**
     * Records the player's selected move and enables the submit button.
     * Called when a player clicks one of the Rock, Paper, or Scissors images.
     */
    private void selectMove(String move) {
        if (client.GetCurrentTurn(sessionId).equals(String.valueOf(player.getPlayerId()))) {
            currentMoveSelection = move;
        }
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
     */
    @FXML
    public void handleSubmitChoice() {
        if (currentMoveSelection != null) {
            client.SubmitMove(sessionId, player.getPlayerId(), currentMoveSelection);
            currentMoveSelection = null;

            // Check current winner
            if (client.GetWinnerID(sessionId) != null) {
                System.out.println("Game ended or something");
            }
        }

//        if (isPlayer1Turn) {
//            player1Choice = playerSelection;
//            playerSelection = "";
//            isPlayer1Turn = false;
//            submitChoiceButton.setDisable(true);
//            resultLabel.setVisible(false);
//            updateTurnDisplay();
//        }
//        else {
//            String player2Choice = playerSelection;
//            playerSelection = "";
//
//            // The player ID that is selected does not matter; moves are applied at the same time
//            String playerId = gameEngine.getNextPlayerId(gameState);
//            GameStateUpdate currentState = platformCore.submitMove(sessionId, playerId, player1Choice + "," + player2Choice);
//            if (currentState.status.equals("MOVE_APPLIED")) {
//                gameState = (RPSGameState) currentState.payload;
//            }
//
//            // Update client screen
//            showMoveDisplays(player1Choice, player2Choice);
//            updateScoreDisplay();
//            showRoundResult(player1Choice, player2Choice);
//            scheduleNextRoundOrEnd();
//        }
    }

    /**
     * Updates the choice display ImageViews to show both players' moves
     * after a round is evaluated.
     */
    private void showMoveDisplays(String p1Move, String p2Move) {
        player1ChoiceDisplay.setImage(getImageForMove(p1Move));
        player2ChoiceDisplay.setImage(getImageForMove(p2Move));
    }

    /**
     * Returns the corresponding Image for a given move string
     * by reusing the image already loaded into the move selection ImageViews.
     * @return The Image associated with that move, or null if unrecognized.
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
    private void updateTurnDisplay(String currentTurn) {
        if (currentTurn.equals(String.valueOf(player.getPlayerId()))) {
            currentTurnLabel.setText("Choose your move");
        } else {
            currentTurnLabel.setText("Opponent's turn");
        }
    }

    /**
     * Reads the current win counts from the game state and refreshes
     * both score labels accordingly.
     */
    private void updateScoreDisplay(String currentScore) {
        String[] wins = currentScore.split("\\|");
        player1ScoreLabel.setText(String.valueOf(wins[0]));
        player2ScoreLabel.setText(String.valueOf(wins[1]));
    }

    /**
     * Determines the winner of a single round based on standard RPS rules.
     * @return The player ID of the round winner, or null if it's a draw.
     */
    private String determineRoundWinner(String p1Move, String p2Move) {
//        if (p1Move.equals(p2Move)) {
//            return null;
//        }
//        boolean p1Wins = (p1Move.equals("Rock") && p2Move.equals("Scissors"))
//                || (p1Move.equals("Paper") && p2Move.equals("Rock"))
//                || (p1Move.equals("Scissors") && p2Move.equals("Paper"));
//
//        return p1Wins ? gameState.getPlayer1Id() : gameState.getPlayer2Id();
        return "";
    }

    /**
     * Displays the result of the completed round in the result label,
     * including the current cumulative score.
     */
    private void showRoundResult(String p1Move, String p2Move) {
//        int[] wins = gameState.getWins();
//        String resultText = "";
//        resultLabel.setVisible(true);
//
//        // Check which player won the current round
//        if (determineRoundWinner(p1Move, p2Move) == null) {
//            resultText = "Round result: Draw";
//        }
//        else if (determineRoundWinner(p1Move, p2Move).equals(gameState.getPlayer1Id())) {
//            resultText = "Round result: Player 1 wins";
//        }
//        else if (determineRoundWinner(p1Move, p2Move).equals(gameState.getPlayer2Id())) {
//            resultText = "Round result: Player 2 wins";
//        }
//        resultLabel.setText(resultText + " | Score " + wins[0] + "-" + wins[1]);
    }

    /**
     * Checks whether the match has ended after a round.
     * If a winner exists, locks the UI and displays the final result.
     * Otherwise, waits 2 seconds before resetting for the next round.
     */
    private void scheduleNextRoundOrEnd(String currentWinner) {
        if (currentWinner != null && !currentWinner.isEmpty()) {
            currentTurnLabel.setText(currentWinner.equals(String.valueOf(player.getPlayerId())) ? "You win!" : "You lost!");
            submitChoiceButton.setDisable(true);
            rockImage.setDisable(true);
            paperImage.setDisable(true);
            scissorImage.setDisable(true);
            scheduler.shutdown();

            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(event -> switchToWinnerScreen(currentWinner));
            delay.play();
        }
    }

    /**
     * Resets all round-specific state and UI elements in preparation
     * for the next round of the match.
     */
    private void resetForNextRound() {
        submitChoiceButton.setDisable(true);
        resultLabel.setVisible(false);
        player1ChoiceDisplay.setImage(null);
        player2ChoiceDisplay.setImage(null);
        rockImage.setDisable(false);
        paperImage.setDisable(false);
        scissorImage.setDisable(false);
    }

    /**
     * Display game result: player 1 wins, player 2 wins, or game tied
     */
    public void switchToWinnerScreen(String currentWinner) {
        Stage gameWindow = (Stage) quitGameButton.getScene().getWindow();

        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);
        popup.initOwner(gameWindow);  // Set the game window as owner so it stays on top

        String displayText;
        String displayColour;
        AnchorPane root = new AnchorPane();
        root.setPrefSize(500, 350);
        root.setStyle("-fx-background-color: #0a0a0a;");

        // Display which player won
        if (!currentWinner.isEmpty() && !currentWinner.equals("Server Error")) {
            if (currentWinner.equals(String.valueOf(player.getPlayerId()))) {
                displayText = "You Win!";
                displayColour = "#d3ffde";
            }
            else {
                displayText = "You Lost!";
                displayColour = "#a78bfa";
            }
        }
        else {
            displayText = "Game Tied!";
            displayColour = "#fbbf24";
        }

        Label title = new Label(displayText);
        title.setLayoutX(0);
        title.setLayoutY(80);
        title.setPrefWidth(500);
        title.setAlignment(Pos.CENTER);
        title.setTextFill(Color.web(displayColour));
        title.setFont(Font.font("Silom", 45));

        Button returnToLobbyBtn = new Button("Return to lobby");
        returnToLobbyBtn.setLayoutX(150);
        returnToLobbyBtn.setLayoutY(220);
        returnToLobbyBtn.setPrefSize(200, 60);
        returnToLobbyBtn.setStyle("-fx-background-color: #a78bfa;" +"-fx-text-fill: white;" +"-fx-font-size: 18px;");
        returnToLobbyBtn.setOnAction(e-> {
            popup.close();

            // End the game session on the server before leaving
            client.EndGameSession(sessionId);

            // Properly shut down the scheduler before leaving
            if (scheduler != null && !scheduler.isShutdown()) {
                scheduler.shutdownNow();
            }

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

        // Center the popup on the game window
        popup.setX(gameWindow.getX() + (gameWindow.getWidth() - 500) / 2);
        popup.setY(gameWindow.getY() + (gameWindow.getHeight() - 350) / 2);

        popup.show();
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