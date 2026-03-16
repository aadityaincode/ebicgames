package ca.ucalgary.seng300.ClientUI;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.awt.event.ActionEvent;

public class LobbyUIController {

    @FXML
    private MenuButton menuBtn;

    @FXML
    private MenuButton matchmakingBtn;

    @FXML
    private Label tttActivePlayers;

    @FXML
    private Label rpsActivePlayers;

    @FXML
    private Label c4ActivePlayers;

    @FXML
    private Button leaderboardBtn;

    @FXML
    private Label playersOnline;

    @FXML
    public void initialize() {
        // Menu Button set up
        menuBtn.getItems().clear();

        MenuItem viewProfile = new MenuItem("view profile");
        MenuItem signOut = new MenuItem("sign out");
        MenuItem exit = new MenuItem("exit");

        menuBtn.getItems().addAll(viewProfile, signOut, exit);

        exit.setOnAction(e -> Platform.exit());

        // Matchmaking Button set up
        matchmakingBtn.getItems().clear();

        MenuItem randomGame = new MenuItem("RANDOM GAME");
        MenuItem ticTacToe = new MenuItem("TIC-TAC-TOE");
        MenuItem rockPaperScissors = new MenuItem("ROCK, PAPER, SCISSORS");
        MenuItem connect4 = new MenuItem("CONNECT 4");

        matchmakingBtn.getItems().addAll(randomGame, ticTacToe, rockPaperScissors, connect4);
    }

    public void getUsername(String username) {
        menuBtn.setText(username);
    }

    public void setTttActivePlayers() {

    }

    public void setRpsActivePlayers() {

    }

    public void setC4ActivePlayers() {

    }

    public void setPlayersOnline() {

    }

    public void setLeaderboardBtn(ActionEvent event) {

    }
}
