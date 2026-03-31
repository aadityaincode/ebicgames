package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.RPSGameEngine;
import ca.ucalgary.seng300.game.engine.TTTGameEngine;
import ca.ucalgary.seng300.game.state.RPSGameState;
import ca.ucalgary.seng300.game.state.TTTGameState;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
    private Button quitGameButton;

    @FXML
    private AnchorPane background;

    @FXML
    private Label whichPlayerTurn;

    @FXML
    private Label player1PointsLabel;

    @FXML
    private Label player2PointsLabel;

    /*
    first = top middle bottom3
    second = left middle right
     */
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

//    private TTTGameEngine engine;
//    private TTTGameState gameState;

    private Player player1;
    private Player player2;

    // tracking points
    private int player1Points = 0;
    private int player2Points = 0;

    // Map each button to its "row, col" move string
    private Map<Button, String> buttonMoveMap;
    Button[] Buttons;

    private boolean BoardLocked = false;
    private int DisabledTiles = 0;

    private PlatformCore platformCore;
    private String sessionId;
    private TTTGameState gameState;
    private TTTGameEngine gameEngine;
    private Player[] players;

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
        platformCore = MainApp.getPlatformCore();
        sessionId = platformCore.getMatchmakingLastRoomId("TTT");
        gameState = (TTTGameState) platformCore.getSessionState(sessionId);
        gameEngine = (TTTGameEngine) platformCore.getSessionEngine(sessionId);
        players = platformCore.getSessionPlayers(sessionId);

        // Initialize game board buttons
        buttonMoveMap = new HashMap<>();
        buttonMoveMap.put(topLeftSquare, "0,0");
        buttonMoveMap.put(topMiddleSquare, "0,1");
        buttonMoveMap.put(topRightSquare, "0,2");
        buttonMoveMap.put(middleLeftSquare, "1,0");
        buttonMoveMap.put(middleMiddleSquare, "1,1");
        buttonMoveMap.put(middleRightSquare, "1,2");
        buttonMoveMap.put(bottomLeftSquare, "2,0");
        buttonMoveMap.put(bottomMiddleSquare, "2,1");
        buttonMoveMap.put(bottomRightSquare, "2,2");
        Buttons = new Button[]{
                topLeftSquare, topMiddleSquare, topRightSquare,
                middleLeftSquare, middleMiddleSquare, middleRightSquare,
                bottomLeftSquare, bottomMiddleSquare, bottomRightSquare
        };

        updatePlayerPointsLabel();
        player1PointsLabel.setVisible(true);
        player2PointsLabel.setVisible(true);
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
     */
    public void handleSubmitChoice(MouseEvent mouseEvent) throws IOException {
        if (BoardLocked) {
            System.out.println("Game has ended or it is not your turn yet!");
            return;
        }

        // Check current button
        Button button = (Button) mouseEvent.getSource();
        String move = buttonMoveMap.get(button);

        // Find the current player and submit the move
        String playerId = gameEngine.getNextPlayerId(gameState);
        GameStateUpdate currentState = platformCore.submitMove(sessionId, playerId, move);
        if (currentState.status.equals("MOVE_APPLIED") || currentState.status.equals("GAME_OVER")) {
            gameState = (TTTGameState) currentState.payload;
            button.setDisable(true);
            DisabledTiles++;

            // Update button text to "X" or "O"
            if (playerId.equals(String.valueOf(players[0].getPlayerId()))) {button.setText("x");}
            else {button.setText("o");}

            // Update client screen
            updateTurnDisplay();
            updatePlayerPointsLabel();
            displayWinLoseTiePopup();
        }
    }

//    public void EvaluateGameState() {
//        if (gameEngine.evaluateEnd(gameState) || DisabledTiles >= 9) {
//            AllowPlayerPlace = false;
//            BoardLocked = true;
//
//            String winnerId = gameState.getWinnerId();
//            if (winnerId == null) {
//                winnerId = "tie";
//            }
//            updatePlayerPointsLabel();
//            final String finalWinnerId = winnerId;
//            PauseTransition delay = new PauseTransition(Duration.millis(500));
//            delay.setOnFinished(e -> displayWinLoseTiePopup(finalWinnerId));
//            delay.play();
//            //displayWinLoseTiePopup(winnerId);
//        }
//    }

//    /**
//     * @param mouseEvent
//     */
//    public void placeXO(MouseEvent mouseEvent){
//
//        // Game End
//
//        // Apply Moves in Game Session Manager
//        if (BoardLocked){
//            return;
//        }
//
//        EvaluateGameState();
//        if (BoardLocked) {
//            return;
//        }
//
//        Button button = (Button) mouseEvent.getSource();
//        // Player 1 Game State
//        String Move = buttonMoveMap.get(button);
//        gameEngine.applyMove(Move, gameState); // set players game state move
//
//        // Local 'Client' Version of the TicTacToe, Sync with Networking Later***********
//
//        if (AllowPlayerPlace == true) {
//            AllowPlayerPlace = false;
//            // Get Pressed Button
//            button.setText("x");
//            button.setDisable(true);
//            DisabledTiles++;
//
//            // Select Random Tile
//            ShowAIPlayerTurn();
//            // setWhichPlayerTurn(); // don't need this currently
//        }
//    }

//    /**
//     * AI player turn logic
//     */
//    public void ShowAIPlayerTurn() {
//        // Test to see if AI Can play
//        EvaluateGameState();
//        if (BoardLocked) {
//            return;
//        }
//
//        whichPlayerTurn.setText("Player 2's Turn");
//        // Create a Transition
//        if (DisabledTiles < 9) {
//            PauseTransition pause = new PauseTransition(Duration.seconds(1));
//            pause.setOnFinished(event -> {
//                // Select Tile
//                SelectTile();
//                EvaluateGameState();
//                if (!BoardLocked){
//                    whichPlayerTurn.setText("Player 1's Turn");
//                    AllowPlayerPlace = true;
//                }
//            });
//            pause.play();
//        } else {
//            // do this without the delay, duplicate code but its whatever
//            whichPlayerTurn.setText("Player 1's Turn");
//            AllowPlayerPlace = true;
//        }
//    }

//    /**
//     * select tile
//     */
//    public void SelectTile() {
//        boolean ButtonSelected = false;
//        while (!ButtonSelected) {
//            int rnum = (int)(Math.random() * Buttons.length);
//            Button RandomButton = Buttons[rnum];
//            if (!RandomButton.isDisabled()) {
//                ButtonSelected = true;
//                RandomButton.setText("o");
//                RandomButton.setDisable(true);
//
//                // AI Player's Game State
//                // Adjust Later Below *****
//
//                String Move = buttonMoveMap.get(RandomButton);
//                gameEngine.applyMove(Move, gameState); // set players game state move
//                DisabledTiles++;
//            }
//        }
//    }

    /**
     * Updates the turn label to indicate which player should make their move.
     */
    private void updateTurnDisplay() {
        if (gameEngine.getNextPlayerId(gameState).equals(String.valueOf(players[0].getPlayerId()))) {
            whichPlayerTurn.setText("Player 1's Turn");
        } else {
            whichPlayerTurn.setText("Player 2's Turn");
        }
    }

    /**
     * Reads the current win counts from the game state and refreshes
     * both score labels accordingly.
     */
    public void updatePlayerPointsLabel() {
        String winnerId = gameState.getWinnerId();
        if (winnerId != null) {
            if (winnerId.equals(String.valueOf(players[0].getPlayerId()))) {
                player1Points += 1;
                player1PointsLabel.setText("Player 1's Points: " + player1Points);
            }
            else if (winnerId.equals(String.valueOf(players[1].getPlayerId()))) {
                player2Points += 1;
                player2PointsLabel.setText("Player 2's Points: " + player2Points);
            }
        }
    }

    /**
     * Displays a popup when the game has ended
     */
    public void displayWinLoseTiePopup() {
        if (gameState.getWinnerId() != null || DisabledTiles >= 9) {
            Stage popup = new Stage();
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.initStyle(StageStyle.UNDECORATED);

            String displayText;
            String displayColour;
            AnchorPane root = new AnchorPane();
            root.setPrefSize(900, 700);
            root.setStyle("-fx-background-color: #0a0a0a;");

            if (gameState.getWinnerId().equals(String.valueOf(players[0].getPlayerId()))) {
                displayText = "You win!";
                displayColour = "#28c840";
            } else if (gameState.getWinnerId().equals(String.valueOf(players[1].getPlayerId()))) {
                displayText = "You lose!";
                displayColour = "#a78bfa";
            } else {
                displayText = "You tied!";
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
}
