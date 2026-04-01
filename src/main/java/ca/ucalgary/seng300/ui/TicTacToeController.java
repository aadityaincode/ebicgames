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

    private int player1Points = 0;
    private int player2Points = 0;

    private Map<Button, String> buttonMoveMap;
    private int DisabledTiles = 0;
    boolean BoardLocked = false;
    Button[] Buttons;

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

        // Get the shared platform core used to access session data
        platformCore = MainApp.getPlatformCore();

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
        // If no session id has been injected yet, restore the last matched TTT room
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = platformCore.getMatchmakingLastRoomId("TTT");
        }
        loadSession();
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

    /**
     * Allows the lobby to reopen a specific Tic-Tac-Toe session.
     * @param sessionId the session to restore
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
        // Reacquire platformcore if the controller was loaded fresh
        if (platformCore == null) {
            platformCore = MainApp.getPlatformCore();
        }
        loadSession();
    }

    /**
     * Reloads the saved session from PlatformCore and refreshes the board UI.
     */
    private void loadSession() {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        // reload the saved state, engine, and players for this session
        gameState = (TTTGameState) platformCore.getSessionState(sessionId);
        gameEngine = (TTTGameEngine) platformCore.getSessionEngine(sessionId);
        players = platformCore.getSessionPlayers(sessionId);

        if (gameState == null || gameEngine == null || players == null) {
            return;
        }
        // redraw the board from the saved state
        renderBoardFromState();
        // refresh the turn label and score labels
        updateTurnDisplay();
        updatePlayerPointsLabel();
        player1PointsLabel.setVisible(true);
        player2PointsLabel.setVisible(true);
    }

    /**
     * Updates all Tic-Tac-Toe buttons so they match the saved board state.
     */
    private void renderBoardFromState() {
        // read the saved board from the current session data
        char[][] board = gameState.getBoard();
        DisabledTiles = 0;
        Button[][] uiBoard = {
                {topLeftSquare, topMiddleSquare, topRightSquare},
                {middleLeftSquare, middleMiddleSquare, middleRightSquare},
                {bottomLeftSquare, bottomMiddleSquare, bottomRightSquare}
        };
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                Button button = uiBoard[row][col];
                char value = board[row][col];

                if (value == 'x' || value == 'X') {
                    button.setText("x");
                    button.setDisable(true);
                    DisabledTiles++;
                } else if (value == 'o' || value == 'O') {
                    button.setText("o");
                    button.setDisable(true);
                    DisabledTiles++;
                } else {
                    button.setText("");
                    button.setDisable(false);
                }
            }
        }
        // lock the board if the game has already ended or all the tiles are filled
        BoardLocked = gameState.getWinnerId() != null || DisabledTiles >= 9;
    }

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
                player1PointsLabel.setText("Player 1 Wins!");
            }
            else if (winnerId.equals(String.valueOf(players[1].getPlayerId()))) {
                player2Points += 1;
                player2PointsLabel.setText("Player 2 Wins!");
            }
        }
    }

    /**
     * Displays a popup when the game has ended
     */
    public void displayWinLoseTiePopup() {
        if (gameState.getWinnerId() != null || DisabledTiles >= 9) {
            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(event -> switchToWinnerScreen());
            delay.play();
        }
    }

    /**
     * Returns true only when the current game has not ended yet
     * @return true if the player can still resume this session
     */
    private boolean isGameUnfinished() {
        return gameState != null && gameState.getWinnerId() == null && DisabledTiles < 9;
    }

    /**
     * Returns the user to the lobby and optionally shows the resume popup
     * @param showResumePopup true when quitting an unfinished game, false when the game already ended
     */
    private void returnToLobby(boolean showResumePopup) {
        Stage stage = (Stage) quitGameButton.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    Objects.requireNonNull(
                            getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                            "Resource not found: /ca.ucalgary.seng300/Lobby.fxml"
                    )
            );
            // load the lobby scene basck into the main stage
            Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
            scene.setFill(Color.web("#0a0a0a"));
            stage.setTitle("Lobby");
            stage.setScene(scene);
            stage.setMinWidth(1280);
            stage.setMinHeight(800);
            stage.setResizable(true);
            stage.show();
            LobbyUIController lobbyController = fxmlLoader.getController();

            // only show the popup if the player quit before the game ended
            if (showResumePopup && isGameUnfinished()) {
                lobbyController.showTurnPopup(sessionId);
            }
        } catch (IOException e) {
            System.err.println("Failed to quit game: " + e.getMessage());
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

        if (gameState.getWinnerId().equals(String.valueOf(players[0].getPlayerId()))) {
            displayText = "Player 1 Wins!";
            displayColour = "#28c840";
        } else if (gameState.getWinnerId().equals(String.valueOf(players[1].getPlayerId()))) {
            displayText = "Player 2 Wins!";
            displayColour = "#a78bfa";
        } else {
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
        returnToLobbyBtn.setOnAction(e -> {
            // Close the winner popup first
            popup.close();
            // Return to the lobby without showing a resume popup, because game already done
            returnToLobby(false);
        });
        root.getChildren().addAll(title, returnToLobbyBtn);
        Scene scene = new Scene(root);
        popup.setScene(scene);
        popup.show();
    }

    /**
     * Handles the in game quit button by returning the player to the lobby
     * A resume popup is shown only if the game is still unfinished
     * @param event action triggered by the Quit button
     */
    public void switchToMainScreen(ActionEvent event) {
        returnToLobby(true);
    }
}
