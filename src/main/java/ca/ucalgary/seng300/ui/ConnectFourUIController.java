package ca.ucalgary.seng300.ui;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.TTTGameEngine;
import ca.ucalgary.seng300.game.state.TTTGameState;
import javafx.fxml.FXML;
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
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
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

//    private CFourGameState gameState;
//    private CFourGameEngine engine;
//    private String p1 ="1";
//    private String p2 ="2";
//    private int p1Score = 0;
//    private int p2Score = 0;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Sets up the background colour, initializes the game engine and state,
     * registers click listeners on the move images, and resets the UI
     * to its default starting state.
     */
    @FXML
    public void initialize(){
        boardGrid.getChildren().clear();
        updateTurnLabel();

        // Initialize platform variables
        platformCore = MainApp.getPlatformCore();
        sessionId = platformCore.getMatchmakingLastRoomId("C4");
        gameState = (CFourGameState) platformCore.getSessionState(sessionId);
        gameEngine = (CFourGameEngine) platformCore.getSessionEngine(sessionId);
        players = platformCore.getSessionPlayers(sessionId);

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
    }

    //handles mouse clicks on the game board
    @FXML
    public void handleBoardClick(MouseEvent event){
        if (gameEngine.evaluateEnd(gameState)) return;

        int col = -1;
        Node clickedNode = (Node) event.getTarget();

        // Check if the user clicked directly on a Circle
        if (clickedNode instanceof Circle) {
            Integer colIndex = GridPane.getColumnIndex(clickedNode);
            col = (colIndex == null) ? 0 : colIndex;
        } else {
            // Fallback: If they managed to click the exact empty space between circles
            double colWidth = boardGrid.getWidth() / 7;
            col = (int) (event.getX() / colWidth);
        }

        // Failsafe to prevent out-of-bounds errors
        if (col < 0 || col > 6) return;

        String move = gameState.getCurrentTurnId() + "," + col;

        if (gameEngine.validateMove(move, gameState)) {
            gameState = (CFourGameState) gameEngine.applyMove(move, gameState);
            renderBoard();
            checkEndState();
        }
    }

    //updates circle colours  to match the internal array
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
    public Node getNode(final int row, final int column, GridPane gridPane) {
        for (Node node : gridPane.getChildren()) {
            Integer rowIndex = GridPane.getRowIndex(node);
            Integer colIndex = GridPane.getColumnIndex(node);

            int r = (rowIndex == null) ? 0 : rowIndex;
            int c = (colIndex == null) ? 0 : colIndex;

            if (r == row && c == column) {
                return node;
            }
        }
        return null;
    }
    //updates UI text to display current player turn
    private void updateTurnLabel() {
        turnLabel.setText("Player " + gameState.getCurrentTurnId() + "'s turn");
    }
    //updates score of winning player
    private void updateScores(String winnerId){
        if(winnerId.equals(String.valueOf(players[0].getPlayerId()))){
            player1Points++;
            player1ScoreLabel.setText(String.valueOf(player1Points));
        }
        else if(winnerId.equals(String.valueOf(players[1].getPlayerId()))){
            player2Points++;
            player2ScoreLabel.setText(String.valueOf(player2Points));
        }
    }

    //evaluates win conditions and then updates the turn label
    private void checkEndState(){
        if (gameEngine.evaluateEnd(gameState)) {
            String winner = gameEngine.getWinnerId(gameState);
            if (winner != null && winner.equals("TIE")) {
                turnLabel.setText("Draw!");
            } else {
                turnLabel.setText("Player " + winner + " Wins!");
                updateScores(winner);
            }
        } else {
            updateTurnLabel();
        }
    }

    /**
     * Handles the "Quit Game" button click. Loads and transitions to the
     * main Lobby scene, replacing the current game screen.
     */
    public void switchToMainScreen(ActionEvent event){
        Stage stage = (Stage) exitButton.getScene().getWindow();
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
