package ca.ucalgary.seng300.ui;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.TTTGameEngine;
import ca.ucalgary.seng300.game.state.TTTGameState;
import ca.ucalgary.seng300.service.PlayerDataStore;
import com.sun.javafx.scene.control.GlobalMenuAdapter;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import ca.ucalgary.seng300.game.engine.CFourGameEngine;
import ca.ucalgary.seng300.game.state.CFourGameState;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Objects;

/**
 * Controller UI for the Connect Four game.
 * @author Parjyot Pannu (parjyot.pannu@ucalgary.ca)
 * @version 1.1
 */

public class ConnectFourUIController {

    @FXML private GridPane boardGrid;
    @FXML private Label player1ScoreLabel;
    @FXML private Label player2ScoreLabel;
    @FXML private Label turnLabel;
    @FXML private Button exitButton;

    private int player1Points = 0;
    private int player2Points = 0;

    private PlatformCore platformCore;
    private String sessionId;
    private CFourGameState gameState;
    private CFourGameEngine gameEngine;
    private Player[] players;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Sets up the background colour, initializes the game engine and state,
     * registers click listeners on the move images, and resets the UI
     * to its default starting state.
     */
    @FXML
    public void initialize(){
        boardGrid.getChildren().clear();

        // Access the shared platformcore session manager
        platformCore = MainApp.getPlatformCore();
        // restore the last matched connect four room is none was injected yet
        if (sessionId == null || sessionId.isBlank()){
            sessionId = platformCore.getMatchmakingLastRoomId("C4");
        }
        loadSession();

        // Create initial connect four grid (6x7)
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
        // only render if the session loaded successfully
        if (gameState != null && gameEngine != null && players != null){
            renderBoard();
            updateTurnLabel();
        }
    }

    /**
     * Handles the submit button click event.
     * On Player 1's turn: stores their move and switches to Player 2's turn.
     * On Player 2's turn: collects their move and evaluates the round.
     */
    public void handleSubmitChoice(MouseEvent mouseEvent) throws IOException {
        if (!gameEngine.evaluateEnd(gameState)) {
            Node targetSpot = (Node) mouseEvent.getTarget();
            int col = -1;

            // Check if the user clicked directly on a circle
            if (targetSpot instanceof Circle) {
                Integer colIndex = GridPane.getColumnIndex(targetSpot);
                col = (colIndex == null) ? 0 : colIndex;
            }
            else {
                double colWidth = boardGrid.getWidth() / 7;
                col = (int) (mouseEvent.getX() / colWidth);
            }
            if (col < 0 || col > 6) { return; }

            // Find the current player and submit the move
            String playerId = gameState.getCurrentTurnId();
            String move = playerId + "," + col;
            GameStateUpdate currentState = platformCore.submitMove(sessionId, playerId, move);
            if (currentState.status.equals("MOVE_APPLIED") || currentState.status.equals("GAME_OVER")) {
                gameState = (CFourGameState) currentState.payload;

                // Update client screen
                renderBoard();
                updateTurnLabel();
                checkEndState();
            }
        }
    }

    /**
     * Allows the lobby to reopen a Connect Four session.
     * @param sessionId the session to restore
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
        // Reacquire platformcore if needed
        if (platformCore == null) {
            platformCore = MainApp.getPlatformCore();
        }
        loadSession();
        // if the board has already been created, redraw it immediately
        if (boardGrid != null && gameState != null) {
            renderBoard();
            updateTurnLabel();
        }
    }

    /**
     * Reloads the current Connect Four session from PlatformCore.
     */
    private void loadSession() {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        // reload the saved game session information
        gameState = (CFourGameState) platformCore.getSessionState(sessionId);
        gameEngine = (CFourGameEngine) platformCore.getSessionEngine(sessionId);
        players = platformCore.getSessionPlayers(sessionId);
    }

    /**
     * Updates the turn label to indicate which player should make their move.
     */
    private void updateTurnLabel() {
        if (gameEngine.getNextPlayerId(gameState).equals(String.valueOf(players[0].getPlayerId()))) {
            turnLabel.setText("Player 1's Turn");
        } else {
            turnLabel.setText("Player 2's Turn");
        }
    }

    /**
     * Reads the current win counts from the game state and refreshes
     * both score labels accordingly.
     */
    private void updateScores(){
        String winnerId = gameState.getWinnerId();
        if (winnerId != null) {
            if (winnerId.equals(String.valueOf(players[0].getPlayerId()))) {
                player1Points += 1;
                player1ScoreLabel.setText(String.valueOf(player1Points));
            }
            else if (winnerId.equals(String.valueOf(players[1].getPlayerId()))) {
                player2Points += 1;
                player2ScoreLabel.setText(String.valueOf(player2Points));
            }
        }
    }

    /**
     * Evaluates win conditions and then updates the turn label
     */
    private void checkEndState() throws IOException {
        if (gameState.getWinnerId() != null || isBoardFull(gameState.getBoard())) {
            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(event -> switchToWinnerScreen());
            delay.play();
        }

        // Check for match winner
        if (gameEngine.evaluateEnd(gameState)) {
            String winner = gameEngine.getWinnerId(gameState);
            if (winner != null) {
                if (winner.equals("TIE")) {
                    turnLabel.setText("Draw!");
                } else {
                    Player winningPlayer = PlayerDataStore.findPlayerByPlayerId(Integer.parseInt(winner));
                    turnLabel.setText("Player " + winningPlayer.getUsername() + " Wins!");
                    updateScores();
                }
            }
        }
    }

    /**
     * Updates circle colours to match the internal array
     */
    public void renderBoard(){
        int[][] board = gameState.getBoard();
        for (Node node : boardGrid.getChildren()) {
            if (node instanceof Circle) {
                Integer r = GridPane.getRowIndex(node);
                Integer c = GridPane.getColumnIndex(node);
                int row = (r == null) ? 0 : r;
                int col = (c == null) ? 0 : c;

                int piece = board[row][col];
                Circle circle = (Circle) getNode(row, col, boardGrid);

                // Update circle colour
                if (circle != null) {
                    if (piece == 1){
                        circle.setFill(Color.web("#28c840"));
                    }
                    else if (piece == 2){
                        circle.setFill(Color.web("#a78bfa"));
                    }
                    else {
                        circle.setFill(Color.WHITE);
                    }
                }
            }
        }
    }

    /**
     * Get the node located at the specified coordinates
     * @param row the current row
     * @param column the current column
     * @param gridPane the grid in which the game is taking place
     * @return the node located at the coordinates, otherwise null if no node exists
     */
    private Node getNode(int row, int column, GridPane gridPane) {
        for (Node node : gridPane.getChildren()) {
            Integer rowIndex = GridPane.getRowIndex(node);
            Integer colIndex = GridPane.getColumnIndex(node);

            int r = (rowIndex == null) ? 0 : rowIndex;
            int c = (colIndex == null) ? 0 : colIndex;
            if (r == row && c == column) { return node; }
        }
        return null;
    }

    /**
     * Check if the current board is full
     * @param board the grid in which the game is taking place
     * @return true if full, otherwise false
     */
    public boolean isBoardFull(int[][] board){
        for (int col = 0; col < 7; col++){
            if (board[0][col] == 0) { return false; }
        }
        return true;
    }

    /**
     * Returns true only when the current Connect Four game has not ended yet
     * @return true if the session can still be resumed
     */
    private boolean isGameUnfinished() {
        return gameState != null && gameState.getWinnerId() == null && !isBoardFull(gameState.getBoard());
    }

    /**
     * Returns the player to the lobby and optionally shows the resume popup
     * @param showResumePopup true when the player quit early, false when the game already ended
     */
    private void returnToLobby(boolean showResumePopup) {
        Stage stage = (Stage) exitButton.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    Objects.requireNonNull(
                            getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                            "Resource not found: /ca.ucalgary.seng300/Lobby.fxml"
                    )
            );
            // load the lobby scene into the current stage
            Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
            scene.setFill(Color.web("#0a0a0a"));
            stage.setTitle("Lobby");
            stage.setScene(scene);
            stage.setMinWidth(1280);
            stage.setMinHeight(800);
            stage.setResizable(true);
            stage.show();
            LobbyUIController lobbyController = fxmlLoader.getController();

            // Show the popup only when the player left before the game ended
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
     * Handles the in-game Exit button by returning the player to the lobby
     * A resume popup is shown only if the game is not finished
     * @param event action triggered by the Exit button
     */
    public void switchToMainScreen(ActionEvent event) {
        returnToLobby(true);
    }
}
