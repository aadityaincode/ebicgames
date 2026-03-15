package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

public class TicTacToeController {
    @FXML
    private Label timer;

    @FXML
    private AnchorPane background;

    @FXML
    private Label whichPlayerTurn;

    @FXML
    private Label player1Points;

    @FXML
    private Label player2Points;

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

    // set background colour to black
    @FXML
    public void initialize(){
        background.setStyle("-fx-background-color: #0a0a0a;");
    }










}
