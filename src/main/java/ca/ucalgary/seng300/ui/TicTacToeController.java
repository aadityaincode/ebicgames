package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.domain.Player;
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
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

/**
 * Controller UI for the TicTacToe game.
 * @author Sonia Popa (sonia.popa@ucalgary.ca)
 * @version 1.1
 */

public class TicTacToeController {

    @FXML
    private TextField chatBar;

    @FXML
    private ListView<String> chatBox;

    @FXML
    private Button quitGameButton;

    @FXML
    private AnchorPane background;

    @FXML
    private Label whichPlayerTurn;

    @FXML
    private Label playerNameLabel;

    @FXML
    private Button topLeftSquare;
    @FXML
    private Button topMiddleSquare;
    @FXML
    private Button topRightSquare;
    @FXML
    private Button middleLeftSquare;
    @FXML
    private Button middleMiddleSquare;
    @FXML
    private Button middleRightSquare;
    @FXML
    private Button bottomLeftSquare;
    @FXML
    private Button bottomMiddleSquare;
    @FXML
    private Button bottomRightSquare;

    private ScheduledExecutorService scheduler;
    private Map<String, Button> buttonMoveMap;
    private Button[] Buttons;
    private int DisabledTiles = 0;
    private boolean opponentQuitPending = false;

    private ClientNetworkingBus client;
    private Player player;
    private Player playerOpponent;
    private String sessionId;
    private String sessionPlayers;
    private int lastMessageCount = 0;  // Track last message count to detect new messages

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Sets up the background colour, initializes the game engine and state,
     * registers click listeners on the move images, and resets the UI
     * to its default starting state.
     */
    @FXML
    public void initialize() throws IOException {
        background.setStyle("-fx-background-color: #0a0a0a;");
        whichPlayerTurn.setVisible(true);
        whichPlayerTurn.setStyle("-fx-font-family: 'Silom'; -fx-font-size: 16px;");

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
        playerNameLabel.setText(player1.getUsername() + " VS " + player2.getUsername());

        // Create a new scheduler for this game session
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        scheduler = Executors.newSingleThreadScheduledExecutor();
        opponentQuitPending = false;  // reset opponen quit state
        DisabledTiles = 0;

        // Initialize game board buttons
        buttonMoveMap = new HashMap<>();
        buttonMoveMap.put("0,0", topLeftSquare);
        buttonMoveMap.put("0,1", topMiddleSquare);
        buttonMoveMap.put("0,2", topRightSquare);
        buttonMoveMap.put("1,0", middleLeftSquare);
        buttonMoveMap.put("1,1", middleMiddleSquare);
        buttonMoveMap.put("1,2", middleRightSquare);
        buttonMoveMap.put("2,0", bottomLeftSquare);
        buttonMoveMap.put("2,1", bottomMiddleSquare);
        buttonMoveMap.put("2,2", bottomRightSquare);
        Buttons = new Button[]{
                topLeftSquare, topMiddleSquare, topRightSquare,
                middleLeftSquare, middleMiddleSquare, middleRightSquare,
                bottomLeftSquare, bottomMiddleSquare, bottomRightSquare
        };
        
        // Clear board state from previous games
        updateTurnDisplay(client.GetCurrentTurn(sessionId));
        clearBoard();
        startClientLoop();
    }

    /**
     * Clear all board state from the previous game
     */
    private void clearBoard() {
        for (Button button : Buttons) {
            button.setText("");
            button.setDisable(false);
        }
    }

    /**
     * Loop through turns and winners every second. Update turns, board, and the winner
     */
    private void startClientLoop() {
        scheduler.scheduleAtFixedRate(() -> {
            String currentTurn = client.GetCurrentTurn(sessionId);
            String currentBoard = client.GetState(sessionId);
            String currentWinner = client.GetWinnerID(sessionId);
            String chatMessages = client.GetChatMessages(sessionId);
            // Poll the server to see if this session is in pending quit state
            String quitStatus = client.GetQuitStatus(sessionId, player.getPlayerId());

            Platform.runLater(() -> {
                Platform.runLater(() -> {
                    updateBoard(currentBoard);
                    updateQuitState(quitStatus);
                    // only show normal turn text while the game is not waiting on a quit decision
                    if (!opponentQuitPending) {
                        updateTurnDisplay(currentTurn);
                    }
                    updateWinnerLabel(currentWinner);
                    // refresh chat with any newly received messages
                    updateChatDisplay(chatMessages);
                });

            });
        }, 0, 100, TimeUnit.MILLISECONDS); // Loop every 0.1 seconds
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
     */
    public void handleSubmitChoice(MouseEvent mouseEvent) {
        // do not allow moves while the opponent is deciding whether to resume or dismiss
        if (opponentQuitPending) {
            return;
        }
        Button button = (Button) mouseEvent.getSource();
        button.setText(" ");
        String move = null;
        for (Map.Entry<String, Button> entry : buttonMoveMap.entrySet()) {
            if (entry.getValue() == button) {
                move = entry.getKey();
                break;
            }
        }

        // Submit the current move
        client.SubmitMove(sessionId, player.getPlayerId(), move);
    }

    /**
     * Updates the turn label to indicate which player should make their move.
     */
    private void updateTurnDisplay(String currentTurn) {
        if (currentTurn.equals(String.valueOf(player.getPlayerId()))) {
            whichPlayerTurn.setText("Your Turn");
            updateBoardEnabled(true);
        } else {
            whichPlayerTurn.setText(playerOpponent.getUsername() + "'s Turn");
            updateBoardEnabled(false);
        }
    }

    /**
     * Updates the local UI when the opponent has left the game page
     * deciding whether to resume or dismiss from the lobby
     * @param quitStatus latest quit status returned by the server
     */
    private void updateQuitState(String quitStatus) {
        // track whether the other player has a pending quit decision
        opponentQuitPending = "QUIT_PENDING_OPPONENT".equals(quitStatus);

        // while the opponent is deciding, lock the board and show a waiting message
        if (opponentQuitPending) {
            whichPlayerTurn.setText("Opponent quit - waiting...");
            whichPlayerTurn.setStyle("-fx-font-family: 'Silom'; -fx-font-size: 16px;");
            updateBoardEnabled(false);
            quitGameButton.setDisable(true);
        } else {
            // re-enable the quit button once the pending quit state is gone
            quitGameButton.setDisable(false);
        }
    }

    /**
     * Updates the turn label to indicate which player won the game
     */
    private void updateWinnerLabel(String currentWinner) {
        if (!currentWinner.isEmpty() && !currentWinner.equals("Server Error")) {
            // Check if it's a tie first
            if (currentWinner.equals("TIE")) {
                whichPlayerTurn.setText("Draw!");
                whichPlayerTurn.setStyle("-fx-font-family: 'Silom'; -fx-font-size: 20px;");
                scheduler.shutdown();
                updateBoardEnabled(false);
                displayWinLoseTiePopup(currentWinner, true);
            } else if (currentWinner.equals(String.valueOf(player.getPlayerId()))) {
                whichPlayerTurn.setText(player.getUsername() + " wins!");
                whichPlayerTurn.setStyle("-fx-font-family: 'Silom'; -fx-font-size: 20px;");
                scheduler.shutdown();
                updateBoardEnabled(false);
                displayWinLoseTiePopup(currentWinner, false);
            } else {
                whichPlayerTurn.setText(playerOpponent.getUsername() + " wins!");
                whichPlayerTurn.setStyle("-fx-font-family: 'Silom'; -fx-font-size: 20px;");
                scheduler.shutdown();
                updateBoardEnabled(false);
                displayWinLoseTiePopup(currentWinner, false);
            }
        }
        // All tiles have been played on (full board) - only check if no winner detected
        else if (DisabledTiles >= 9) {
            whichPlayerTurn.setText("Draw!");
            whichPlayerTurn.setStyle("-fx-font-family: 'Silom'; -fx-font-size: 20px;");
            scheduler.shutdown();
            updateBoardEnabled(false);
            displayWinLoseTiePopup(currentWinner, true);
        }
    }

    /**
     * Update the current session board
     * @param boardState the state of the client board
     */
    public void updateBoard(String boardState) {
        if (boardState == null || boardState.isEmpty()) return;

        // Board format = "x,0,1|o,1,1|..."
        String[] tiles = boardState.split("\\|");
        for (String tile : tiles) {
            String[] parts = tile.split(",");
            String piece = parts[0];
            String coord = parts[1] + "," + parts[2];
            Button button = buttonMoveMap.get(coord);
            if (button != null) {
                button.setText(piece);
                button.setDisable(true);
            }
        }
        DisabledTiles = tiles.length;
    }

    /**
     * Toggles the tiles on the board to lock/unlock them for player turns
     * @param enabled true to enable tiles, false to disable
     */
    private void updateBoardEnabled(boolean enabled) {
        for (Button entry : Buttons) {
            if (!enabled) {
                entry.setDisable(true);
            } else {
                // keep already played squares disabled when reenabling the board
                boolean occupied = entry.getText() != null && !entry.getText().isEmpty() && !entry.getText().equals(" ");
                entry.setDisable(occupied);
            }
        }
    }

    public void displayWinLoseTiePopup(String currentWinner, boolean isTie) {
        PauseTransition delay = new PauseTransition(Duration.seconds(2));
        delay.setOnFinished(event -> switchToWinnerScreen(currentWinner, isTie));
        delay.play();
    }

    /**
     * Display game result: player 1 wins, player 2 wins, or game tied
     */
    public void switchToWinnerScreen(String currentWinner, boolean isTie) {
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

        // Check if it's a tie first
        if (isTie) {
            displayText = "Game Tied!";
            displayColour = "#fbbf24";
        }
        // Display which player won
        else if (!currentWinner.isEmpty() && !currentWinner.equals("Server Error")) {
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
        returnToLobbyBtn.setStyle("-fx-background-color: #a78bfa;" +"-fx-text-fill: white;" +"-fx-font-size: 18px;" + "-fx-font-family: 'Silom';");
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
    public void switchToMainScreen(ActionEvent event){
        // do not allow this player to quit while the opponent already has a pending decision
        if (opponentQuitPending) {
            return;
        }
        // Properly shut down the scheduler before leaving
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        // mark this session as pending quit instead of ending it right away
        client.RequestQuit(sessionId, player.getPlayerId());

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
            // restore the current player on the newly loaded lobby controller
            LobbyUIController lobbyController = fxmlLoader.getController();
            lobbyController.setCurrentPlayer(player);
        } catch (IOException e) {
            System.err.println("Failed to quit game: " + e.getMessage());
        }
    }

    /**
     * Sends the message entered in the chat bar to the server
     *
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
