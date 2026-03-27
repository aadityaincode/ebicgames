package ca.ucalgary.seng300.ui;
import ca.ucalgary.seng300.domain.Player;
import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import ca.ucalgary.seng300.game.engine.CFourGameEngine;
import ca.ucalgary.seng300.game.state.CFourGameState;
import javafx.scene.shape.Circle;


public class ConnectFourUIController {

    @FXML private GridPane boardGrid;
    @FXML private Label player1;
    @FXML private Label player2;
    @FXML private Label turnLabel;
    @FXML private Label timerLabel;
    @FXML private Button exitButton;

    private CFourGameState gameState;
    private CFourGameEngine engine;
    private String p1 ="1";
    private String p2 ="2";
    private int p1score = 0;
    private int p2score = 0;

    @FXML
    public void initialize(){
        engine = new CFourGameEngine();

        Player[] players = new Player[]{
                new Player(Integer.parseInt(p1)),
                new Player(Integer.parseInt(p2))
        };
        gameState = (CFourGameState) engine.createInitialState(players);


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


    }


    public void renderBoard(){
        int[][] board = gameState.getBoard();
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 7; col++) {
                int piece = board[row][col];



            }
        }
    }


}
