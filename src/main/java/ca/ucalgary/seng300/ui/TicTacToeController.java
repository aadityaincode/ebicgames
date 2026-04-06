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
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.state.TTTGameState;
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

    private ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private Map<String, Button> buttonMoveMap;
    private Button[] Buttons;
    private int DisabledTiles = 0;
    private String CurrentTile = "x";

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

        // Initialize platform variables
        client = MainApp.getNetworkingClient();
        player = MainApp.getCurrentPlayer();
        sessionId = client.GetSessionID(player.getPlayerId());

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
        startClientLoop();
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
            System.out.println("Turn:" + currentTurn);
            System.out.println("Board:" + currentBoard);
            System.out.println("Winner:" + currentWinner);
        }, 0, 500, TimeUnit.MILLISECONDS); // Loop every 0.1 seconds
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
     */
    public void handleSubmitChoice(MouseEvent mouseEvent) {
        Button button = (Button) mouseEvent.getSource();
        button.setText(CurrentTile);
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
            scheduler.close();
            displayWinLoseTiePopup();
        }
        if (DisabledTiles >= 9) {
            whichPlayerTurn.setText("Draw!");
        }
    }

    /**
     * Update the current session board
     * @param boardState the state of the client board
     */
    public void updateBoard(String boardState) {
        if (boardState == null || boardState.isEmpty()) return;

        // Board Format = "x,0,1|o,1,1|.. etc, decompiles string into parameters.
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
            PauseTransition delay = new PauseTransition(Duration.seconds(2));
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
     * Handles the "Quit Game" button click. Loads and transitions to the
     * main Lobby scene, replacing the current game screen.
     */
    public void switchToMainScreen(ActionEvent event){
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





//public class TicTacToeController {
//
//    @FXML private Button quitGameButton;
//    @FXML private AnchorPane background;
//    @FXML private Label whichPlayerTurn;  // <-- removed the stray 's' below this
//
//    @FXML private Button topLeftSquare;
//    @FXML private Button topMiddleSquare;
//    @FXML private Button topRightSquare;
//    @FXML private Button middleLeftSquare;
//    @FXML private Button middleMiddleSquare;
//    @FXML private Button middleRightSquare;
//    @FXML private Button bottomLeftSquare;
//    @FXML private Button bottomMiddleSquare;
//    @FXML private Button bottomRightSquare;
//
//    @FXML private ListView<String> chatBox;
//    @FXML private TextField chatBar;
//
//    public String SessionID;
//    public int PlayerID;
//    public ClientNetworkingBus Client = MainApp.getNetworkingClient();
//    public boolean YourTurn;
//
//    private Map<String, Button> boardMap = new HashMap<>();
//    public String XorO = "x";
//
//    @FXML
//    public void initialize() {
//        // maps each button to a board
//        boardMap.put("0,0", topLeftSquare);
//        boardMap.put("0,1", topMiddleSquare);
//        boardMap.put("0,2", topRightSquare);
//        boardMap.put("1,0", middleLeftSquare);
//        boardMap.put("1,1", middleMiddleSquare);
//        boardMap.put("1,2", middleRightSquare);
//        boardMap.put("2,0", bottomLeftSquare);
//        boardMap.put("2,1", bottomMiddleSquare);
//        boardMap.put("2,2", bottomRightSquare);
//
//        background.setStyle("-fx-background-color: #0a0a0a;");
//        // Gets Session ID & Player ID
//        PlayerID = MainApp.getCurrentPlayer().getPlayerId();
//        SessionID = Client.GetSessionID(PlayerID);
//
//        whichPlayerTurn.setText(SessionID);
//
//        // Sets up board based on the current session
//        if (PlayerID == Integer.parseInt(Client.GetCurrentTurn(SessionID))) {
//            whichPlayerTurn.setText("Your Turn");
//            YourTurn = true;
//            XorO = "x";
//        } else {
//            whichPlayerTurn.setText("Other players turn");
//            YourTurn = false;
//            SetOtherPlayerTurn();
//            XorO = "o";
//        }
//        // Starts Polling
//        startPolling();
//    }
//
//    // Disables every button
//    private void SetOtherPlayerTurn() {
//        for (Map.Entry<String, Button> entry : boardMap.entrySet()) {
//            entry.getValue().setDisable(true);
//        }
//    }
//
//    // Sets Current Players Turn
//    private void setCurrentPlayerTurn() {
//        // Checks if text label contains x or o, if not then re-enable button
//        for (Map.Entry<String, Button> entry : boardMap.entrySet()) {
//            String text = entry.getValue().getText();
//            if (text == null || text.isEmpty()) {
//                entry.getValue().setDisable(false);
//            }
//        }
//    }
//
//    // Places XO and calls Submit Move on Client Networking Bus
//    @FXML
//    private void handleSubmitChoice(MouseEvent event) {
//        Button clicked = (Button) event.getSource();
//        clicked.setText(XorO);
//        String move = null;
//        for (Map.Entry<String, Button> entry : boardMap.entrySet()) {
//            if (entry.getValue() == clicked) {
//                move = entry.getKey();
//                break;
//            }
//        }
//        // Submits Current Move
//        Client.SubmitMove(SessionID, PlayerID, move);
//        SetOtherPlayerTurn(); // Redundant with current polling setup but extra safety
//    }
//
//    // Updates the current players turn
//    public void UpdateTurn(String currentTurn) {
//        if (MainApp.getCurrentPlayer().getPlayerId() == Integer.parseInt(currentTurn)) {
//            whichPlayerTurn.setText("Your Turn");
//            YourTurn = true;
//            setCurrentPlayerTurn();
//        } else {
//            whichPlayerTurn.setText("Other player turns");
//            YourTurn = false;
//            SetOtherPlayerTurn();
//        }
//    }
//
//    // Updates the board based on String Parameters
//    public void UpdateBoard(String boardState) {
//        if (boardState == null || boardState.isEmpty()) return;
//
//        // Board Format = "x,0,1|o,1,1|.. etc, decompiles string into parameters.
//        String[] tiles = boardState.split("\\|");
//        for (String tile : tiles) {
//            String[] parts = tile.split(",");
//            String piece = parts[0];
//            String coord = parts[1] + "," + parts[2];
//
//            Button button = boardMap.get(coord);
//            if (button != null) {
//                button.setText(piece);
//                button.setDisable(true);
//            }
//        }
//    }
//
//    // Winner End Condition, might need to get changed
//    public void EvaluateWinner(String WinnerID) {
//        if (WinnerID == null || WinnerID.isEmpty() || !WinnerID.matches("\\d+")) return;
//        int winnerId = Integer.parseInt(WinnerID);
//        if (winnerId == PlayerID) {
//            // Set Win Condition
//        }
//    }
//
//    // Data Poller
//    private ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
//
//
//    // Start Polling, calls ClientNetworkingBus methods to gather additional
//    // data from the server, and does actions based on the data.
//    private void startPolling() {
//        scheduler.scheduleAtFixedRate(() -> {
//            // Gets Current Data from Server
//            String currentTurn = Client.GetCurrentTurn(SessionID);
//            String CurrentBoard = Client.GetState(SessionID);
//            String CurrentWinner = Client.GetWinnerID(SessionID);
//            Platform.runLater(() -> {
//                // Calls Function Updates
//                UpdateTurn(currentTurn);
//                UpdateBoard(CurrentBoard);
//                EvaluateWinner(CurrentWinner);
//            });
//
//        }, 0, 500, TimeUnit.MILLISECONDS); // poll every 500ms
//    }
//
//    @FXML
//    private void switchToMainScreen() {
//        // TODO: implement screen switching logic here
//    }
//
//    /**
//     * Sends the message entered in the chat bar to the chat box
//     * The chat will be prefixed with the current player's username
//     *
//     * @param event action triggered by pressing enter
//     */
//    public void sendMessage(ActionEvent event) {
//        // Get the user's message and username
//        String message = chatBar.getText().trim();
//        Player currentUser = LobbyUIController.getCurrentPlayer();
//        String username = currentUser.getUsername();
//
//        // Display the username on the chat box and scroll once we get to the max size of the box
//        if (!message.isEmpty()) {
//            chatBox.getItems().add(username + ":" + " " + message);
//            chatBar.clear();
//            chatBox.scrollTo(chatBox.getItems().size() - 1);
//        }
//    }
//}
