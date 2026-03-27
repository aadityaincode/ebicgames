package ca.ucalgary.seng300.ui;
import ca.ucalgary.seng300.domain.Player;
import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import ca.ucalgary.seng300.game.engine.CFourGameEngine;
import ca.ucalgary.seng300.game.state.CFourGameState;


public class ConnectFourUIController {

    @FXML private Pane pane;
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



}
