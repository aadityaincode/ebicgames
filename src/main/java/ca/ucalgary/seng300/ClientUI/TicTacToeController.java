package ca.ucalgary.seng300.ClientUI;

import java.io.IOException;
import java.util.Objects;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

public class TicTacToeController {

    // JUST FOR TESTING UNTIL BACKEND CREATED
    boolean isPlayer1 = true;
    boolean isPlayer2 = false;

    @FXML
    private Button quitGameButton;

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

    Button[] Buttons;
    int DisabledTiles = 0;


    // set background colour to black
    @FXML
    public void initialize(){
        background.setStyle("-fx-background-color: #0a0a0a;");
        whichPlayerTurn.setVisible(true);
        whichPlayerTurn.setText("Player 1's Turn");
        Buttons = new Button[]{topLeftSquare, topMiddleSquare, topRightSquare, middleLeftSquare, middleMiddleSquare, middleRightSquare, bottomLeftSquare, bottomLeftSquare, bottomMiddleSquare, bottomRightSquare};
    }

    boolean AllowPlayerPlace = true;

    // Adjusted Code to make 'AI'-like behaviour.

    public void placeXO(MouseEvent mouseEvent){
        if (AllowPlayerPlace == true) {
            AllowPlayerPlace = false;
            // Get Pressed Button
            Button button = (Button) mouseEvent.getSource();
            button.setText("O");
            button.setDisable(true);
            DisabledTiles++;
            // Select Random Tile
            if (DisabledTiles <= 8) {
                ShowAIPlayerTurn();
            }
            // setWhichPlayerTurn(); // don't need this currently
        }
    }

    // Use this for networking below:

    public void ShowAIPlayerTurn() {
        whichPlayerTurn.setText("Player 2's Turn");
        // Create a Transition
        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(event -> {
            // Select Tile
            SelectTile();
            whichPlayerTurn.setText("Player 1's Turn");
            AllowPlayerPlace = true;
        });
        pause.play();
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

    // Advanced Tik Tak Toe AI

    public void SelectTile() {
        boolean ButtonSelected = false;
        while (!ButtonSelected) {
            int rnum = (int)(Math.random() * Buttons.length);
            Button RandomButton = Buttons[rnum];
            if (!RandomButton.isDisabled()) {
                ButtonSelected = true;
                RandomButton.setText("x");
                RandomButton.setDisable(true);
                DisabledTiles++;
            }
        }
    }

     public void switchToMainScreen(ActionEvent event){
         Stage stage = (Stage) quitGameButton.getScene().getWindow();
         try {
             FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/Lobby.fxml"),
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

    public void updatePlayerPoints(){
        // TODO: add when player wins, update points
    }

}
