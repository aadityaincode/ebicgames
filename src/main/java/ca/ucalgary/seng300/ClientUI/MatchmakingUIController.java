package ca.ucalgary.seng300.ClientUI;


/**
 * Controller for Matchmaking UI once a game has been selected and in queue
 * @author Kevin Hu
 */

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Objects;

public class MatchmakingUIController {

    //FXML nodes
    @FXML private MenuButton menuBtn;
    @FXML private MenuButton matchmakingBtn;
    @FXML private Button     leaderboardBtn;
    @FXML private Label      playersOnline;

    @FXML private Label gameNameLabel;   // e.g. "Tic-Tac-Toe"
    @FXML private Label queueCountLabel; // big number
    @FXML private Label timerLabel;      // "00:00"
    @FXML private Button leaveQueueBtn;

    // Internal state
    private String   selectedGame   = "";
    private Timeline queueTimer;
    private int      elapsedSeconds = 0;

    // ───────────────
    // initialize
    // ───────────────

    @FXML
    public void initialize() {

        // ── Menu (username) button
        menuBtn.getItems().clear();
        MenuItem viewProfile = new MenuItem("view profile");
        MenuItem signOut     = new MenuItem("sign out");
        MenuItem backToLobby = new MenuItem("back to lobby");
        MenuItem exit        = new MenuItem("exit");
        menuBtn.getItems().addAll(viewProfile, signOut, backToLobby, exit);

        backToLobby.setOnAction(e -> leaveQueueAndGoTo("Lobby"));
        exit.setOnAction(e -> Platform.exit());

        // Matchmaking button — switch game while already queuing
        matchmakingBtn.getItems().clear();
        MenuItem randomGame        = new MenuItem("RANDOM GAME");
        MenuItem ticTacToe         = new MenuItem("TIC-TAC-TOE");
        MenuItem rockPaperScissors = new MenuItem("ROCK, PAPER, SCISSORS");
        MenuItem connect4          = new MenuItem("CONNECT 4");
        matchmakingBtn.getItems().addAll(randomGame, ticTacToe, rockPaperScissors, connect4);

        ticTacToe.setOnAction(e         -> switchGame("Tic-Tac-Toe"));
        rockPaperScissors.setOnAction(e -> switchGame("Rock, Paper, Scissors"));
        connect4.setOnAction(e          -> switchGame("Connect 4"));
        randomGame.setOnAction(e        -> switchGame("Random Game"));

        // Start timer immediately
        startQueueTimer();
    }

    /**
     * Set the game that was selected in the lobby.
     *
     * Usage in LobbyUIController:
     *   MatchmakingUIController ctrl = loader.getController();
     *   ctrl.setSelectedGame("Tic-Tac-Toe");
     */
    public void setSelectedGame(String gameName) {
        this.selectedGame = gameName;
        if (gameNameLabel != null) {
            gameNameLabel.setText(gameName);
        }
    }

    /** Forward the username from the lobby so the menu button matches. */
    public void setUsername(String username) {
        if (menuBtn != null) {
            menuBtn.setText(username);
        }
    }

    /**
     * Called by the networking/core layer when the server sends a queue update.
     * Thread-safe.
     */
    public void updateQueueCount(int count) {
        Platform.runLater(() -> queueCountLabel.setText(String.valueOf(count)));
    }

    /**
     * Called by the networking/core layer when a match is found.
     * Stops the timer and loads the game scene.
     */
    public void onMatchFound() {
        Platform.runLater(() -> {
            stopQueueTimer();
            // Derive FXML name from game — adjust mappings as needed
            String fxmlName = switch (selectedGame) {
                case "Tic-Tac-Toe"            -> "TicTacToe";
                case "Rock, Paper, Scissors"  -> "RockPaperScissors";
                case "Connect 4"              -> "Connect4";
                default                       -> "Lobby";
            };
            loadFXML(fxmlName);
        });
    }

    /** Update the players-online label in the bottom-right corner. */
    public void setPlayersOnline(int count) {
        playersOnline.setText(count + " players online");
    }

    // ─────────────────────
    // FXML handlers
    // ─────────────────────

    @FXML
    public void leaveQueue(ActionEvent event) {
        leaveQueueAndGoTo("Lobby");
    }

    // ─────────────────────
    // Private helpers
    // ─────────────────────

    /** Player chose a different game from the matchmaking menu while queuing. */
    private void switchGame(String gameName) {
        stopQueueTimer();
        elapsedSeconds = 0;
        timerLabel.setText("00:00");
        setSelectedGame(gameName);
        startQueueTimer();
        // TODO: tell server to switch queue to gameName
    }

    private void leaveQueueAndGoTo(String fxmlName) {
        stopQueueTimer();
        // TODO: tell server player left the queue
        loadFXML(fxmlName);
    }

    private void startQueueTimer() {
        queueTimer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    elapsedSeconds++;
                    timerLabel.setText(String.format("%02d:%02d",
                            elapsedSeconds / 60, elapsedSeconds % 60));
                })
        );
        queueTimer.setCycleCount(Animation.INDEFINITE);
        queueTimer.play();
    }

    private void stopQueueTimer() {
        if (queueTimer != null) {
            queueTimer.stop();
            queueTimer = null;
        }
    }

    private void loadFXML(String fxmlName) {
        Stage stage = (Stage) leaveQueueBtn.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                    getClass().getResource("/ca.ucalgary.seng300/" + fxmlName + ".fxml"),
                    "Resource not found: " + fxmlName + ".fxml"));
            Scene scene = new Scene(loader.load(), 900, 600);
            stage.setTitle(fxmlName);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load " + fxmlName + " UI: " + e.getMessage());
        }
    }
}