package ca.ucalgary.seng300.ui;
import ca.ucalgary.seng300.domain.Player;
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


public class ConnectFourUIController {

    @FXML private GridPane boardGrid;
    @FXML private Label player1ScoreLabel;
    @FXML private Label player2ScoreLabel;
    @FXML private Label turnLabel;
    @FXML private Label timerLabel;
    @FXML private Button exitButton;

    private CFourGameState gameState;
    private CFourGameEngine engine;
    private String p1 ="1";
    private String p2 ="2";
    private int p1Score = 0;
    private int p2Score = 0;

    @FXML
    public void initialize(){
        engine = new CFourGameEngine();

        Player[] players = new Player[]{
                new Player(Integer.parseInt(p1)),
                new Player(Integer.parseInt(p2))
        };
        gameState = (CFourGameState) engine.createInitialState(players);
        updateTurnLabel();


    }
    @FXML
    public void handleBoardClick(MouseEvent event){
        if (engine.evaluateEnd(gameState)) return;

        double colWidth = boardGrid.getWidth()/7;
        int col = (int) (event.getX() / colWidth);

        String move = gameState.getCurrentTurnId() + ":" + col;

        if(engine.validateMove(move, gameState)){
            gameState = (CFourGameState) engine.applyMove(move, gameState);

        }
        renderBoard();
        checkEndState();


    }


    public void renderBoard(){
        int[][] board = gameState.getBoard();
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 7; col++) {
                int piece = board[row][col];
                Circle circle = (Circle) getNode(row, col, boardGrid);
                if (circle != null){
                    if (piece == 1){
                        circle.setFill(Color.web("#28c840)"));

                    }
                    else if (piece == 2){
                        circle.setFill(Color.web("#a78bfa"));
                    }
                    else{
                        circle.setFill(Color.WHITE);
                    }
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
    private void updateTurnLabel() {
        turnLabel.setText("Player " + gameState.getCurrentTurnId() + "'s turn");
    }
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


}
