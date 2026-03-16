package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

import java.awt.event.ActionEvent;

public class TicTacToeController {

    // JUST FOR TESTING UNTIL BACKEND CREATED
    boolean isPlayer1 = true;
    boolean isPlayer2 = false;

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
        whichPlayerTurn.setVisible(true);
        whichPlayerTurn.setText("Player 1's Turn");
    }

    public void placeXO(MouseEvent mouseEvent){
        if (isPlayer1 && !isPlayer2){
            Button button = (Button) mouseEvent.getSource();
            button.setText("O");
            // switch turns
            isPlayer1 = false;
            isPlayer2 = true;
        } else {
            Button button = (Button) mouseEvent.getSource();
            button.setText("X");
            // switch turns
            isPlayer1 = true;
            isPlayer2 = false;
        }
        setWhichPlayerTurn();
    }

    public void setWhichPlayerTurn(){
        if (isPlayer1 && !isPlayer2){
            whichPlayerTurn.setVisible(true);
            whichPlayerTurn.setText("Player 1's Turn");
        } else {
            whichPlayerTurn.setVisible(true);
            whichPlayerTurn.setText("Player 2's Turn");
        }
    }

}
