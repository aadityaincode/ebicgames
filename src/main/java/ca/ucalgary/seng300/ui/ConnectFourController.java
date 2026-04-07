package ca.ucalgary.seng300.ui;

import java.io.IOException;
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
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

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

            // Build the 6x7 game board
            boardGrid.getChildren().clear();
            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 7; col++) {
                    Circle circle = new Circle(42.0);
                    circle.setFill(Color.WHITE);
                    circle.setStroke(Color.BLACK);
                    GridPane.setHalignment(circle, javafx.geometry.HPos.CENTER);
                    GridPane.setValignment(circle, javafx.geometry.VPos.CENTER);
                    boardGrid.add(circle, col, row);
                }
            }
            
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
     * Loop through every 100ms. Update turn, board, winner, and chat
     */
    private void startClientLoop() {
        scheduler.scheduleAtFixedRate(() -> {
            String chatMessages = client.GetChatMessages(sessionId);
            
            Platform.runLater(() -> {
                updateChatDisplay(chatMessages);
            });
        }, 0, 100, TimeUnit.MILLISECONDS); // Loop every 0.1 seconds
    }

    /**
     * Display game result with player 1 wins, player 2 wins, or game tied
     */
    private void updateChatDisplay(String allMessages) {
        if (allMessages == null || allMessages.isEmpty()) {
            return;
        }

        // Count messages to detect new ones
        String[] messages = allMessages.split("\\|");
        if (messages.length > lastMessageCount) {
            // Display new messages only
            for (int i = lastMessageCount; i < messages.length; i++) {
                chatBox.getItems().add(messages[i]);
            }
            chatBox.scrollTo(chatBox.getItems().size() - 1);
            lastMessageCount = messages.length;
        }
    }

    /**
     * Send a chat message to the server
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
     * Take user back to the main lobby
     */
    @FXML
    public void switchToMainScreen(ActionEvent event) {
        // Shutdown the scheduler when leaving the game
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
        
        Stage stage = (Stage) exitButton.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                    "Resource not found: /ca.ucalgary.seng300/fxml/Lobby.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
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
