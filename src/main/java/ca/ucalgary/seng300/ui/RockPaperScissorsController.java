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
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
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
    private TextField chatBar;

    @FXML
    private ListView<String> chatBox;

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
    private Text player1ScoreName;

    @FXML
    private Text player2ScoreName;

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
    private boolean displayingRoundResults;
    private boolean finishedDisplayingRoundResults; // Gives time to process round results

    private ClientNetworkingBus client;
    private Player player;
    private Player playerOpponent;
    private String sessionId;
    private String sessionPlayers;
    private int lastMessageCount = 0;  // Track last message count to detect new messages
    private boolean pendingQuitLocked = false; // true while a quit decision is pending
    private String lastQuitStatus = "NONE"; // track last seen quit state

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
        player1ScoreName.setText(player1.getUsername());
        player2ScoreName.setText(player2.getUsername());

        // Create a new scheduler for this game session
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        scheduler = Executors.newSingleThreadScheduledExecutor();
        displayingRoundResults = false;
        finishedDisplayingRoundResults = true;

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
            String quitStatus = client.GetQuitStatus(sessionId, player.getPlayerId());
            String currentWinner = client.GetWinnerID(sessionId);
            String chatMessages = client.GetChatMessages(sessionId);
            Platform.runLater(() -> {
                handlePendingQuitState(quitStatus); // lock/unlock controls based on server quit state
                // chat can still refresh
                updateChatDisplay(chatMessages);
                scheduleNextRoundOrEnd(currentWinner);
                // only update active game UI when session is not locked by a pending quit
                if (!pendingQuitLocked && !displayingRoundResults) {
                    String currentTurn = client.GetCurrentTurn(sessionId);
                    String currentMoves = client.GetState(sessionId);
                    updateTurnDisplay(currentTurn);
                    updateScoreDisplay(currentMoves);
                }
            });
        }, 0, 100, TimeUnit.MILLISECONDS);
    }

    /**
     * Locks or unlocks the local RPS controls based on the current quit status
     */
    private void handlePendingQuitState(String quitStatus) {
        if (quitStatus == null || quitStatus.isBlank()) {
            quitStatus = "NONE";
        }
        // avoid resetting game controls every 100ms if status has not changed
        if (quitStatus.equals(lastQuitStatus)) {
            return;
        }
        lastQuitStatus = quitStatus;
        boolean shouldLock =
                "QUIT_PENDING_SELF".equals(quitStatus) || "QUIT_PENDING_OPPONENT".equals(quitStatus);
        pendingQuitLocked = shouldLock;

        if (shouldLock) {
            currentMoveSelection = null;
            // disable when other player in lobby popup
            submitChoiceButton.setDisable(true);
            quitGameButton.setDisable(true);
            rockImage.setDisable(true);
            paperImage.setDisable(true);
            scissorImage.setDisable(true);
            if ("QUIT_PENDING_OPPONENT".equals(quitStatus)) {
                currentTurnLabel.setText("Opponent quit. Waiting for quit decision...");
            } else {
                currentTurnLabel.setText("Quit pending. Return to lobby to resume or dismiss.");
            }
            return;
        }
        // unlock controls again if pending quit has been cleared
        quitGameButton.setDisable(false);
        rockImage.setDisable(false);
        paperImage.setDisable(false);
        scissorImage.setDisable(false);
        // do not force submit button off here because player may already be selecting a move
        if (currentMoveSelection != null) {
            submitChoiceButton.setDisable(false);
        }
    }

    /**
     * Records the player's selected move and enables the submit button.
     * Called when a player clicks one of the Rock, Paper, or Scissors images.
     */
    private void selectMove(String move) {
        // do not allow move selection while quit is pending
        if (pendingQuitLocked) {
            return;
        }
        if (client.GetCurrentTurn(sessionId).equals(String.valueOf(player.getPlayerId()))) {
            currentMoveSelection = move;
            submitChoiceButton.setDisable(false);
        }
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
     */
    @FXML
    public void handleSubmitChoice() {
        // ignore submits while the session is paused by a quit
        if (pendingQuitLocked) {
            return;
        }
        if (currentMoveSelection != null) {
            client.SubmitMove(sessionId, player.getPlayerId(), currentMoveSelection);
            submitChoiceButton.setDisable(true);
            currentMoveSelection = null;
            finishedDisplayingRoundResults = true;
        }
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
            currentTurnLabel.setText("Choose Your Move");
        } else {
            currentTurnLabel.setText("Opponent's Turn");
        }

        // Update label to show your move
        if (currentTurn.equals(String.valueOf(player.getPlayerId())) && currentMoveSelection != null) {
            currentTurnLabel.setText(currentMoveSelection + " selected");
        }
    }

    /**
     * Determines the winner of a single round based on standard RPS rules.
     * @return The player ID of the round winner, or null if it's a draw.
     */
    private int determineRoundWinner(String p1Move, String p2Move) {
        if (p1Move.equals(p2Move)) {
            return 0;
        }
        boolean p1Wins = (p1Move.equals("Rock") && p2Move.equals("Scissors"))
                || (p1Move.equals("Paper") && p2Move.equals("Rock"))
                || (p1Move.equals("Scissors") && p2Move.equals("Paper"));
        return p1Wins ? player.getPlayerId() : playerOpponent.getPlayerId();
    }

    /**
     * Reads the current win counts from the game state and refreshes
     * both score labels accordingly.
     */
    private void updateScoreDisplay(String currentScore) {
        String[] split = currentScore.split(",");
        String[] moves = split[0].split("\\|");
        String[] wins = split[1].split("\\|");
        player1ScoreLabel.setText(String.valueOf(wins[0]));
        player2ScoreLabel.setText(String.valueOf(wins[1]));

        // Check if both players have made a move
        if (finishedDisplayingRoundResults && moves[0].length() > 1 && moves[1].length() > 1) {
            String resultText = "";
            showMoveDisplays(moves[0], moves[1]);
            resultLabel.setVisible(true);
            displayingRoundResults = true;
            finishedDisplayingRoundResults = false;

            // Check which player won the current round
            if (determineRoundWinner(moves[0], moves[1]) == 0) {
                resultText = "Round Result: Draw";
            }
            else if (determineRoundWinner(moves[0], moves[1]) == player.getPlayerId()) {
                resultText = "Round Result: You Win";
            }
            else if (determineRoundWinner(moves[0], moves[1]) == playerOpponent.getPlayerId()) {
                resultText = "Round Result: You Lose";
            }
            resultLabel.setText(resultText + " | Score " + wins[0] + "-" + wins[1]);

            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(event -> {
                displayingRoundResults = false;
                resultLabel.setVisible(false);
                resetForNextRound();
            });
            delay.play();
        }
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
        // another quit is already pending, so stay on the game page
        if (pendingQuitLocked) {
            return;
        }
        // Properly shut down the scheduler before leaving
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        // mark this session as pending quit instead of ending it right away
        boolean quitAccepted = false;
        if (client != null && sessionId != null && !sessionId.isBlank() && player != null){
            quitAccepted = client.RequestQuit(sessionId, player.getPlayerId());
        }
        if (!quitAccepted) {
            // restart polling if the quit was rejected because the player must remain in the game
            if (scheduler == null || scheduler.isShutdown()) {
                scheduler = Executors.newSingleThreadScheduledExecutor();
                startClientLoop();
            }
            return;
        }

        Stage stage = (Stage) quitGameButton.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                    "Resource not found: /ca.ucalgary.seng300/Lobby.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 1150, 900);
            stage.setTitle("Lobby");
            stage.setScene(scene);
            stage.setMinWidth(1150);
            stage.setMinHeight(900);
            stage.setResizable(false);
            stage.show();
            // restore the current player on the newly loaded lobby controller
            LobbyUIController lobbyController = fxmlLoader.getController();
            lobbyController.setCurrentPlayer(player);
        } catch (IOException e) {
            System.err.println("Failed to quit game: " + e.getMessage());
        }
    }

    /**
     * Sends the message entered in the chat bar to the server
     * @param event action triggered by pressing enter
     */
    public void sendMessage(ActionEvent event) {
        String message = chatBar.getText().trim();

        if (!message.isEmpty()) {
            // Send message to server
            client.SendChatMessage(sessionId, player.getPlayerId(), message);
            chatBar.clear();
        }
    }

    /**
     * Updates the chat display with all messages from the session
     * @param allMessages concatenated messages separated by "|"
     */
    private void updateChatDisplay(String allMessages) {
        if (allMessages == null || allMessages.isEmpty()) {
            return;
        }

        // Count messages to detect new ones
        String[] messages = allMessages.split("\\|");
        if (messages.length > lastMessageCount) {
            // Display new messages
            for (int i = lastMessageCount; i < messages.length; i++) {
                chatBox.getItems().add(messages[i]);
            }
            chatBox.scrollTo(chatBox.getItems().size() - 1);
            lastMessageCount = messages.length;
        }
    }
}