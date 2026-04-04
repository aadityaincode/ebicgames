package ca.ucalgary.seng300.ui;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

public class TicTacToeController {

    @FXML private Label player1PointsLabel;
    @FXML private Label player2PointsLabel;
    @FXML private Button quitGameButton;
    @FXML private AnchorPane background;
    @FXML private Label whichPlayerTurn;  // <-- removed the stray 's' below this

    @FXML private Button topLeftSquare;
    @FXML private Button topMiddleSquare;
    @FXML private Button topRightSquare;
    @FXML private Button middleLeftSquare;
    @FXML private Button middleMiddleSquare;
    @FXML private Button middleRightSquare;
    @FXML private Button bottomLeftSquare;
    @FXML private Button bottomMiddleSquare;
    @FXML private Button bottomRightSquare;

    public String SessionID;
    public ClientNetworkingBus Client = MainApp.getNetworkingClient();

    @FXML
    public void initialize() {
        background.setStyle("-fx-background-color: #0a0a0a;");
        whichPlayerTurn.setText("Player 1's Turn");
        SessionID = Client.GetSessionID(MainApp.getCurrentPlayer().getPlayerId());
    }

    @FXML
    private void placeXO(MouseEvent event) {
        Button clicked = (Button) event.getSource();
        // TODO: implement game logic here
    }

    @FXML
    private void switchToMainScreen() {
        // TODO: implement screen switching logic here
    }


}