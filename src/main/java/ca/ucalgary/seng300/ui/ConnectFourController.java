package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

/**
 * Controller UI for ConnectFour
 * @author parjyotpannu
 * @version 1.1
 */

public class ConnectFourController {

    @FXML
    private GridPane boardGrid;
    @FXML
    private Label turnLabel;
    @FXML
    private Label playerNameLabel;
    @FXML
    private Button exitButton;

    @FXML
    private ListView<String> chatBox;
    @FXML
    private TextField chatBar;

    private ScheduledExecutorService scheduler;
    private ClientNetworkingBus client;
    private Player player;
    private Player playerOpponent;
    private String sessionId;
    private int lastMessageCount = 0;  // Track last message count to detect new messages
    private int[][] board = new int[6][7];  // Store board state from server (0=empty, 1=player1, 2=player2)
    private boolean opponentQuitPending = false; // Tracks whether the opponent has left the game page

    /**
     * sets up game board and identifies players
     * @throws IOException
     */
    @FXML
    public void initialize() throws IOException {
        try {
            // Initialize platform variables
            client = MainApp.getNetworkingClient();
            player = MainApp.getCurrentPlayer();
            sessionId = client.GetSessionID(player.getPlayerId());
            String sessionPlayers = client.GetPlayers(sessionId);
            String[] sessionPlayerTable = sessionPlayers.split(",");

            // Determine players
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
            // reset pending-quit UI state whenever the c4 screen opens
            opponentQuitPending = false;

            // Build the 6x7 game board
            boardGrid.getChildren().clear();
            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 7; col++) {
                    Circle circle = new Circle(38.0);
                    circle.setFill(Color.WHITE);
                    circle.setStroke(Color.BLACK);
                    circle.setOnMouseClicked(event -> handleBoardClick(event));  // Add click handler
                    GridPane.setHalignment(circle, javafx.geometry.HPos.CENTER);
                    GridPane.setValignment(circle, javafx.geometry.VPos.CENTER);
                    boardGrid.add(circle, col, row);
                }
            }
            renderBoard();

            // Clear chat box from previous games
            chatBox.getItems().clear();

            // Get initial message count to establish baseline
            // This prevents old messages from previous games being displayed
            String initialMessages = client.GetChatMessages(sessionId);
            if (initialMessages != null && !initialMessages.isEmpty()) {
                lastMessageCount = initialMessages.split("\\|").length;
            } else {
                lastMessageCount = 0;
            }

            // Start polling loop to sync server state
            startClientLoop();

        } catch (Exception e) {
            System.err.println("Failed to initialize ConnectFour game: " + e.getMessage());
            e.printStackTrace();
            throw new IOException("Failed to initialize ConnectFourController", e);
        }
    }

    /**
     * Poll server every 100ms for game state updates
     */
    private void startClientLoop() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                String currentTurn = client.GetCurrentTurn(sessionId);
                String currentBoard = client.GetState(sessionId);
                String currentWinner = client.GetWinnerID(sessionId);
                String chatMessages = client.GetChatMessages(sessionId);

                // Poll the server to see if thi session is currently waiting
                String quitStatus = client.GetQuitStatus(sessionId, player.getPlayerId());

                Platform.runLater(() -> {
                    updateBoard(currentBoard);
                    updateQuitState(quitStatus);

                    // Poll the server to see if this session is currently waiting
                    if (!opponentQuitPending) {
                        updateTurnDisplay(currentTurn);
                    }
                    updateWinnerLabel(currentWinner);
                    updateChatDisplay(chatMessages);
                });
            } catch (Exception e) {
                System.err.println("ERROR in polling loop: " + e.getMessage());
            }
        }, 0, 100, TimeUnit.MILLISECONDS); // Loop every 0.1 seconds
    }

    /**
     * Display all chat messages
     */
    private void updateChatDisplay(String allMessages) {
        if (allMessages == null || allMessages.trim().isEmpty()) {
            return;
        }

        String[] allMsgs = allMessages.split("\\|", -1);
        List<String> validMessages = new ArrayList<>();
        for (String msg : allMsgs) {
            if (!msg.trim().isEmpty()) {
                validMessages.add(msg.trim());
            }
        }

        if (validMessages.size() > lastMessageCount) {
            for (int i = lastMessageCount; i < validMessages.size(); i++) {
                chatBox.getItems().add(validMessages.get(i));
            }
            if (!chatBox.getItems().isEmpty()) {
                chatBox.scrollTo(chatBox.getItems().size() - 1);
            }
            lastMessageCount = validMessages.size();
        }
    }

    /** Send chat message to server */
    public void sendMessage(ActionEvent event) {
        String message = chatBar.getText().trim();
        if (!message.isEmpty()) {
            client.SendChatMessage(sessionId, player.getPlayerId(), message);
            chatBar.clear();
        }
    }

    /** Exit game and return to lobby */
    @FXML
    public void switchToMainScreen(ActionEvent event) {
        // do not allow this player to quit while the opponent already has
        if (opponentQuitPending) {
            return;
        }

        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
        // Mark this session as pending quit instead of ending it immediately.
        client.RequestQuit(sessionId, player.getPlayerId());

        Stage stage = (Stage) exitButton.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                    "Resource not found: /ca.ucalgary.seng300/fxml/Lobby.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
            scene.setFill(Color.web("#0a0a0a"));
            stage.setTitle("Lobby");
            stage.setScene(scene);
            stage.setMinWidth(1280);
            stage.setMinHeight(800);
            stage.setResizable(true);
            stage.show();
            // restore the current player on the loaded lobby controller
            LobbyUIController lobbyController = fxmlLoader.getController();
            lobbyController.setCurrentPlayer(player);
        } catch (IOException e) {
            System.err.println("Failed to quit game: " + e.getMessage());
        }
    }

    /** Parse board state from server and update internal representation */
    private void updateBoard(String boardState) {
        if (boardState == null || boardState.isEmpty()) {
            return;
        }

        String[] tiles = boardState.split("\\|");
        for (String tile : tiles) {
            String[] parts = tile.split(",");
            if (parts.length == 3) {
                try {
                    int piece = Integer.parseInt(parts[0]);
                    int row = Integer.parseInt(parts[1]);
                    int col = Integer.parseInt(parts[2]);
                    board[row][col] = piece;
                } catch (NumberFormatException e) {
                    System.err.println("ERROR parsing board tile: " + tile);
                }
            }
        }
        renderBoard();
    }

    /** Render board circles with current piece colors */
    private void renderBoard() {
        for (javafx.scene.Node node : boardGrid.getChildren()) {
            if (node instanceof Circle) {
                Circle circle = (Circle) node;
                int row = GridPane.getRowIndex(circle);
                int col = GridPane.getColumnIndex(circle);
                int piece = board[row][col];

                if (piece == 1) {
                    circle.setFill(Color.web("#d3ffde"));
                } else if (piece == 2) {
                    circle.setFill(Color.web("#a78bfa"));
                } else {
                    if (client.GetCurrentTurn(sessionId).equals(String.valueOf(player.getPlayerId()))) {
                        circle.setFill(Color.web("#FFFFFF"));
                    } else {
                        circle.setFill(Color.web("#C0C0C0"));
                    }
                }
            }
        }
    }

    /**
     * Display whose turn it is
     */
    private void updateTurnDisplay(String currentTurn) {
        // preserve the waiting state while the opponent is deciding in the lobby
        if (opponentQuitPending) {
            return;
        }

        if (currentTurn == null || currentTurn.isEmpty() || currentTurn.equals("INVALID_SESSION")) {
            turnLabel.setText("Waiting...");
            updateBoardEnabled(false);
            return;
        }

        if (currentTurn.equals(String.valueOf(player.getPlayerId()))) {
            turnLabel.setText("Your Turn");
            updateBoardEnabled(true);
        } else {
            turnLabel.setText(playerOpponent.getUsername() + "'s Turn");
            updateBoardEnabled(false);
        }
    }

    /**
     * Updates the local C4 UI based on the current quit status returned
     * When the opponent has left the game page and is deciding in the lobby
     * the board must remain locked and the local player must wait
     * @param quitStatus the latest quit status for this player in this session
     */
    private void updateQuitState(String quitStatus) {
        // player only needs to lock the UI when the other player is the one who left the game page and has not decided yet
        opponentQuitPending = "QUIT_PENDING_OPPONENT".equals(quitStatus);

        if (opponentQuitPending) {
            turnLabel.setText("Opponent quit - waiting.");
            turnLabel.setStyle("-fx-font-size: 16px;");

            // prevent any moves while the quit decision is pending.
            updateBoardEnabled(false);

            // prevent this player from also trying to quit while the session
            exitButton.setDisable(true);
        } else {
            // enable the quit button once the pending state clears
            exitButton.setDisable(false);
        }
    }

    /**
     * Enable or disable board circles
     */
    private void updateBoardEnabled(boolean enabled) {
        for (javafx.scene.Node node : boardGrid.getChildren()) {
            if (node instanceof Circle) {
                node.setDisable(!enabled);
            }
        }
    }

    /**
     * Submit move to server when circle is clicked
     */
    private void handleBoardClick(javafx.scene.input.MouseEvent event) {
        // do not allow any move submission while the opponent is deciding
        if (opponentQuitPending) {
            return;
        }
        if (!(event.getSource() instanceof Circle)) {
            return;
        }
        Circle clickedCircle = (Circle) event.getSource();
        Integer columnIndex = GridPane.getColumnIndex(clickedCircle);

        // reports a missing column index.
        if (columnIndex == null) {
            return;
        }
        String move = player.getPlayerId() + "," + columnIndex;
        client.SubmitMove(sessionId, player.getPlayerId(), move);
    }

    /**
     * Show game result (win/lose/tie)
     */
    private void updateWinnerLabel(String winnerId) {
        if (winnerId == null || winnerId.isEmpty()) {
            return;
        }

        updateBoardEnabled(false);
        boolean isTie = "TIE".equals(winnerId);
        String outcome;
        if (isTie) {
            outcome = "TIE";
            turnLabel.setText("Draw!");
        } else if (winnerId.equals(String.valueOf(player.getPlayerId()))) {
            outcome = "WIN";
            turnLabel.setText("You Win!");
        } else {
            outcome = "LOSE";
            turnLabel.setText(playerOpponent.getUsername() + " Wins!");
        }
        turnLabel.setStyle("-fx-font-size: 20px;");
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
        displayWinLoseTiePopup(outcome);
    }

    /**
     * Display win/lose/tie popup after 2-second delay
     */
    private void displayWinLoseTiePopup(String outcome) {
        javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2));
        delay.setOnFinished(event -> switchToWinnerScreen(outcome));
        delay.play();
    }

    /**
     * Switch to winner/loser/tie screen after game ends
     */
    private void switchToWinnerScreen(String outcome) {
        Stage gameWindow = (Stage) exitButton.getScene().getWindow();

        Stage popup = new Stage();
        popup.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        popup.initStyle(javafx.stage.StageStyle.UNDECORATED);
        popup.initOwner(gameWindow);

        String displayText;
        String displayColour;

        if ("TIE".equals(outcome)) {
            displayText = "Game Tied!";
            displayColour = "#fbbf24";
        } else if ("WIN".equals(outcome)) {
            displayText = "You Win!";
            displayColour = "#d3ffde";
        } else {
            displayText = "You Lost!";
            displayColour = "#a78bfa";
        }

        javafx.scene.layout.AnchorPane root = new javafx.scene.layout.AnchorPane();
        root.setPrefSize(500, 350);
        root.setStyle("-fx-background-color: #0a0a0a;");

        javafx.scene.control.Label title = new javafx.scene.control.Label(displayText);
        title.setLayoutX(0);
        title.setLayoutY(80);
        title.setPrefWidth(500);
        title.setAlignment(javafx.geometry.Pos.CENTER);
        title.setTextFill(Color.web(displayColour));
        title.setFont(javafx.scene.text.Font.font("Silom", 45));

        javafx.scene.control.Button returnToLobbyBtn = new javafx.scene.control.Button("Return to lobby");
        returnToLobbyBtn.setLayoutX(150);
        returnToLobbyBtn.setLayoutY(220);
        returnToLobbyBtn.setPrefSize(200, 60);
        returnToLobbyBtn.setStyle("-fx-background-color: #a78bfa;-fx-text-fill: white;-fx-font-size: 18px;");
        returnToLobbyBtn.setOnAction(e -> {
            popup.close();
            client.EndGameSession(sessionId);
            if (scheduler != null && !scheduler.isShutdown()) {
                scheduler.shutdownNow();
            }

            Stage stage = (Stage) exitButton.getScene().getWindow();
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                        "Resource not found: /ca.ucalgary.seng300/fxml/Lobby.fxml")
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
}

