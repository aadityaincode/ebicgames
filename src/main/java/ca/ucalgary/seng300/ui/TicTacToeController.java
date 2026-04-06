package ca.ucalgary.seng300.ui;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.domain.Player;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


import java.util.HashMap;
import java.util.Map;

public class TicTacToeController {

    @FXML private Label player1PointsLabel;
    @FXML private Label player2PointsLabel;
    @FXML private Button quitGameButton;
    @FXML private AnchorPane background;
    @FXML private Label whichPlayerTurn;  // <-- removed the stray 's' below this

    @FXML private Button topLeftSquare;
    @FXML private Button topMiddleSquare;
    @FXML private Button topRightSquare;
    @FXML private Button middleLeftSquare;
    @FXML private Button middleMiddleSquare;
    @FXML private Button middleRightSquare;
    @FXML private Button bottomLeftSquare;
    @FXML private Button bottomMiddleSquare;
    @FXML private Button bottomRightSquare;

    @FXML private ListView<String> chatBox;
    @FXML private TextField chatBar;

    public String SessionID;
    public int PlayerID;
    public ClientNetworkingBus Client = MainApp.getNetworkingClient();
    public boolean YourTurn;

    private Map<String, Button> boardMap = new HashMap<>();
    public String XorO = "x";

    @FXML
    public void initialize() {
        // maps each button to a board
        boardMap.put("0,0", topLeftSquare);
        boardMap.put("0,1", topMiddleSquare);
        boardMap.put("0,2", topRightSquare);
        boardMap.put("1,0", middleLeftSquare);
        boardMap.put("1,1", middleMiddleSquare);
        boardMap.put("1,2", middleRightSquare);
        boardMap.put("2,0", bottomLeftSquare);
        boardMap.put("2,1", bottomMiddleSquare);
        boardMap.put("2,2", bottomRightSquare);

        background.setStyle("-fx-background-color: #0a0a0a;");
        // Gets Session ID & Player ID
        PlayerID = MainApp.getCurrentPlayer().getPlayerId();
        SessionID = Client.GetSessionID(PlayerID);

        whichPlayerTurn.setText(SessionID);

        // Sets up board based on the current session
        if (PlayerID == Integer.parseInt(Client.GetCurrentTurn(SessionID))) {
            whichPlayerTurn.setText("Your Turn");
            YourTurn = true;
            XorO = "x";
        } else {
            whichPlayerTurn.setText("Other players turn");
            YourTurn = false;
            SetOtherPlayerTurn();
            XorO = "o";
        }
        // Starts Polling
        startPolling();
    }

    // Disables every button
    private void SetOtherPlayerTurn() {
        for (Map.Entry<String, Button> entry : boardMap.entrySet()) {
            entry.getValue().setDisable(true);
        }
    }

    // Sets Current Players Turn
    private void setCurrentPlayerTurn() {
        // Checks if text label contains x or o, if not then re-enable button
        for (Map.Entry<String, Button> entry : boardMap.entrySet()) {
            String text = entry.getValue().getText();
            if (text == null || text.isEmpty()) {
                entry.getValue().setDisable(false);
            }
        }
    }

    // Places XO and calls Submit Move on Client Networking Bus
    @FXML
    private void placeXO(MouseEvent event) {
        Button clicked = (Button) event.getSource();
        clicked.setText(XorO);
        String move = null;
        for (Map.Entry<String, Button> entry : boardMap.entrySet()) {
            if (entry.getValue() == clicked) {
                move = entry.getKey();
                break;
            }
        }
        // Submits Current Move
        Client.SubmitMove(SessionID, PlayerID, move);
        SetOtherPlayerTurn(); // Redundant with current polling setup but extra safety
    }

    // Updates the current players turn
    public void UpdateTurn(String currentTurn) {
        if (MainApp.getCurrentPlayer().getPlayerId() == Integer.parseInt(currentTurn)) {
            whichPlayerTurn.setText("Your Turn");
            YourTurn = true;
            setCurrentPlayerTurn();
        } else {
            whichPlayerTurn.setText("Other player turns");
            YourTurn = false;
            SetOtherPlayerTurn();
        }
    }

    // Updates the board based on String Parameters
    public void UpdateBoard(String boardState) {
        if (boardState == null || boardState.isEmpty()) return;

        // Board Format = "x,0,1|o,1,1|.. etc, decompiles string into parameters.
        String[] tiles = boardState.split("\\|");
        for (String tile : tiles) {
            String[] parts = tile.split(",");
            String piece = parts[0];
            String coord = parts[1] + "," + parts[2];

            Button button = boardMap.get(coord);
            if (button != null) {
                button.setText(piece);
                button.setDisable(true);
            }
        }
    }

    // Winner End Condition, might need to get changed
    public void EvaluateWinner(String WinnerID) {
        if (WinnerID == null || WinnerID.isEmpty() || !WinnerID.matches("\\d+")) return;
        int winnerId = Integer.parseInt(WinnerID);
        if (winnerId == PlayerID) {
            // Set Win Condition
        }
    }

    // Data Poller
    private ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();


    // Start Polling, calls ClientNetworkingBus methods to gather additional
    // data from the server, and does actions based on the data.
    private void startPolling() {
        scheduler.scheduleAtFixedRate(() -> {
            // Gets Current Data from Server
            String currentTurn = Client.GetCurrentTurn(SessionID);
            String CurrentBoard = Client.GetState(SessionID);
            String CurrentWinner = Client.GetWinnerID(SessionID);
            Platform.runLater(() -> {
                // Calls Function Updates
                UpdateTurn(currentTurn);
                UpdateBoard(CurrentBoard);
                EvaluateWinner(CurrentWinner);
            });

        }, 0, 500, TimeUnit.MILLISECONDS); // poll every 500ms
    }

    @FXML
    private void switchToMainScreen() {
        // TODO: implement screen switching logic here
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
