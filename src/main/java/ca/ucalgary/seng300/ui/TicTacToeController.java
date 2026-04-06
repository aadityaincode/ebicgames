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

    private ClientNetworkingBus client;
    private Player player;
    private String sessionId;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Sets up the background colour, initializes the game engine and state,
     * registers click listeners on the move images, and resets the UI
     * to its default starting state.
     */
    @FXML
    public void initialize(){
        background.setStyle("-fx-background-color: #0a0a0a;");
        whichPlayerTurn.setVisible(true);
        whichPlayerTurn.setText("Player 1's Turn");
        whichPlayerTurn.setStyle("-fx-font-size: 16px;");

        // Initialize platform variables
        client = MainApp.getNetworkingClient();
        player = MainApp.getCurrentPlayer();
        sessionId = client.GetSessionID(player.getPlayerId());

        // Display player name
        playerNameLabel.setText("Player: " + player.getUsername());

        // Reset game state variables
        DisabledTiles = 0;
        
        // Create a new scheduler for this game session
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        scheduler = Executors.newSingleThreadScheduledExecutor();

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
            Platform.runLater(() -> {
                updateTurnDisplay(currentTurn);
                updateBoard(currentBoard);
                updateWinnerLabel(currentWinner);
            });
        }, 0, 100, TimeUnit.MILLISECONDS); // Loop every 0.1 seconds
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
     */
    public void handleSubmitChoice(MouseEvent mouseEvent) {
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
        DisabledTiles++;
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
            whichPlayerTurn.setText("Other Player's Turn");
            updateBoardEnabled(false);
        }
    }

    /**
     * Updates the turn label to indicate which player won the game
     */
    private void updateWinnerLabel(String currentWinner) {
        if (!currentWinner.isEmpty() && !currentWinner.equals("Server Error")) {
            if (currentWinner.equals(String.valueOf(player.getPlayerId()))) {
                whichPlayerTurn.setText("You Win!");
            } else {
                whichPlayerTurn.setText("You Lost!");
            }
            // Set smaller font for win/lose messages to fit on screen
            whichPlayerTurn.setStyle("-fx-font-size: 20px;");
            scheduler.close(); // Break out of update loop
            updateBoardEnabled(false); // Disable board for both players
            displayWinLoseTiePopup(); // Switch to winner screen
        }
        if (DisabledTiles >= 9) {
            whichPlayerTurn.setText("Draw!");
            whichPlayerTurn.setStyle("-fx-font-size: 20px;");
        }
    }

    /**
     * Update the current session board
     * @param boardState the state of the client board
     */
    public void updateBoard(String boardState) {
        if (boardState == null || boardState.isEmpty()) return;

        // Board format = "x,0,1|o,1,1|...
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
    }

    /**
     * Toggles the tiles on the board to lock/unlock them for player turns
     * @param enabled true to enable tiles, false to disable
     */
    private void updateBoardEnabled(boolean enabled) {
        for (Button entry : Buttons) {
            entry.setDisable(!enabled);
        }
    }

    /**
     * Displays a popup when the game has ended
     */
    public void displayWinLoseTiePopup() {
        if (!client.GetWinnerID(sessionId).isEmpty() || DisabledTiles >= 9) {
            PauseTransition delay = new PauseTransition(Duration.seconds(1));
            delay.setOnFinished(event -> switchToWinnerScreen());
            delay.play();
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

        // Display which player won
        if (!client.GetWinnerID(sessionId).isEmpty()) {
            if (client.GetCurrentTurn(sessionId).equals(String.valueOf(player.getPlayerId()))) {
                displayText = "You Win!";
                displayColour = "#28c840";
            }
            else {
                displayText = "You Lost!";
                displayColour = "#a78bfa";
            }
        }
        else {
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
        popup.show();
    }

    /**
     * Handles the "Quit Game" button click. Loads and transitions to the
     * main Lobby scene, replacing the current game screen.
     */
    public void switchToMainScreen(ActionEvent event){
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
        } catch (IOException e) {
            System.err.println("Failed to quit game: " + e.getMessage());
        }
    }

    /**
     * Sends the message entered in the chat bar to the chat box
     * The chat will be prefixed with the current player's username
     *
     * @param event action triggered by pressing enter
     */
    public void sendMessage(ActionEvent event) {
        // Get the user's message and username
        String message = chatBar.getText().trim();
        Player currentUser = LobbyUIController.getCurrentPlayer();
        String username = currentUser.getUsername();

        // Display the username on the chat box and scroll once we get to the max size of the box
        if (!message.isEmpty()) {
            chatBox.getItems().add(username + ":" + " " + message);
            chatBar.clear();
            chatBox.scrollTo(chatBox.getItems().size() - 1);
        }
    }
}