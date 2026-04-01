package ca.ucalgary.seng300.ui;
import java.io.IOException;
import java.util.Objects;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.CFourGameEngine;
import ca.ucalgary.seng300.game.state.CFourGameState;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class ConnectFourUIController {

    @FXML private GridPane boardGrid;
    @FXML private Label player1ScoreLabel;
    @FXML private Label player2ScoreLabel;
    @FXML private Label turnLabel;
    @FXML private Button exitButton;

    private CFourGameState gameState;
    private CFourGameEngine engine;
    private String p1 ="1";
    private String p2 ="2";
    private int p1Score = 0;
    private int p2Score = 0;

    @FXML
    public void initialize(){
        //intializes engine and players
        engine = new CFourGameEngine();

        Player[] players = new Player[]{
            new Player(p1),
            new Player(p2)
        };
        gameState = (CFourGameState) engine.createInitialState(players);
        updateTurnLabel();

        //clears any existing fxml nodes and builds a strict 6x7 grid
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

    }
    //handles mouse clicks on the game board
    @FXML
    public void handleBoardClick(MouseEvent event){
        if (engine.evaluateEnd(gameState)) {
            return;
        }

        int col = -1;
        Node clickedNode = (Node) event.getTarget();

        // Check if the user clicked directly on a Circle
        if (clickedNode instanceof Circle) {
            Integer colIndex = GridPane.getColumnIndex(clickedNode);
            if (colIndex == null) {
                col = 0;
            } else {
                col = colIndex;
            }
        } else {
            // Fallback: If they managed to click the exact empty space between circles
            double colWidth = boardGrid.getWidth() / 7;
            col = (int) (event.getX() / colWidth);
        }

        // Failsafe to prevent out-of-bounds errors
        if (col < 0 || col > 6) {
            return;
        }

        String move = gameState.getCurrentTurnId() + ":" + col;

        if (engine.validateMove(move, gameState)) {
            gameState = (CFourGameState) engine.applyMove(move, gameState);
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
                int row;
                if (r == null) {
                    row = 0;
                } else {
                    row = r;
                }
                int col;
                if (c == null) {
                    col = 0;
                } else {
                    col = c;
                }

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
        if(winnerId.equals(p1)){
            p1Score++;
            player1ScoreLabel.setText(String.valueOf(p1Score));
        }
        else if(winnerId.equals(p2)){
            p2Score++;
            player2ScoreLabel.setText(String.valueOf(p2Score));
        }
    }

    //evaluates win conditions and then updates the turn label
    private void checkEndState(){
        if (engine.evaluateEnd(gameState)) {
            String winner = engine.getWinnerId(gameState);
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
    //takes user back to the main lobby
    @FXML
    public void switchToMainScreen(ActionEvent event) {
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
        } catch (IOException e) {
            System.err.println("Failed to quit game: " + e.getMessage());
        }
    }


}
