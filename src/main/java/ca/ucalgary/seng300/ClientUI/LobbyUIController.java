package ca.ucalgary.seng300.ClientUI;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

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
    private TextField searchBar;

    @FXML
    private ListView<String> listOfPlayers;

    @FXML
    private ListView<String> tttPlayers;

    @FXML
    private ListView<String> rpsPlayers;

    @FXML
    private ListView<String> c4Players;

    //TESTING
    ArrayList<String> names = new ArrayList<>(Arrays.asList("Alex", "Sonia", "Kait"));

    ArrayList<String> tttPlayersNames = new ArrayList<>(Arrays.asList("Alex" , "Sonia", "Kait"));

    ArrayList<String> c4PlayersNames = new ArrayList<>(Arrays.asList("Alex", "Kait"));

    ArrayList<String> rpsPlayersNames = new ArrayList<>(Arrays.asList("Alex", "Kait", "Sonia", "Caleb"));

    @FXML
    public void initialize() {
        // Menu Button set up
        menuBtn.getItems().clear();

        MenuItem viewProfile = new MenuItem("view profile");
        MenuItem signOut = new MenuItem("sign out");
        MenuItem backToLogin = new MenuItem("back to login");
        MenuItem exit = new MenuItem("exit");

        menuBtn.getItems().addAll(viewProfile, signOut, backToLogin, exit);

        // Matchmaking Button set up
        matchmakingBtn.getItems().clear();

        MenuItem randomGame = new MenuItem("RANDOM GAME");
        MenuItem ticTacToe = new MenuItem("TIC-TAC-TOE");
        MenuItem rockPaperScissors = new MenuItem("ROCK, PAPER, SCISSORS");
        MenuItem connect4 = new MenuItem("CONNECT 4");

        matchmakingBtn.getItems().addAll(randomGame, ticTacToe, rockPaperScissors, connect4);

        //TESTING
        listOfPlayers.getItems().addAll(names);
        tttPlayers.getItems().addAll(tttPlayersNames);
        rpsPlayers.getItems().addAll(rpsPlayersNames);
        c4Players.getItems().addAll(c4PlayersNames);
        getUsername("Kaitlyn");

        exit.setOnAction(e -> Platform.exit());
        ticTacToe.setOnAction(this::openTicTacToe);
        connect4.setOnAction(this::openConnect4);
        rockPaperScissors.setOnAction(this::openRockPaperScissors);
        backToLogin.setOnAction(this::backToLogin);
    }

    public void loadFXML(String fxmlName, MenuButton button) {
        Stage stage = (Stage) button.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/" + fxmlName + ".fxml"),
                    "Resource not found: " + fxmlName)
            );
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle(fxmlName);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load " + fxmlName + " UI: " + e.getMessage());
        }
    }

    public void openTicTacToe(ActionEvent event) {
        loadFXML("TicTacToe", matchmakingBtn);
    }

    public void openConnect4(ActionEvent event) {
        loadFXML("Connect4", matchmakingBtn);
    }

    public void openRockPaperScissors(ActionEvent event) {
        loadFXML("RockPaperScissors", matchmakingBtn);
    }

    public void backToLogin(ActionEvent event) {
        Stage stage = (Stage) matchmakingBtn.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/Login.fxml"),
                    "Resource not found: /ca.ucalgary.seng300/Login.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle("Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load Login UI: " + e.getMessage());
        }
    }

    @FXML
    void searchForPlayer(javafx.scene.input.KeyEvent event) {
        listOfPlayers.getItems().clear();
        listOfPlayers.getItems().addAll(searchList(searchBar.getText(), names));
    }

    private List<String> searchList(String searchUsers, List<String> listOfUsers) {
        List<String> searchNames = Arrays.asList(searchUsers.trim().split(" "));

        return listOfUsers.stream().filter(input -> {
            return searchNames.stream().allMatch(word ->
                    input.toLowerCase().contains(word.toLowerCase()));
        }).collect(Collectors.toList());
    }


    public void activePlayers(String filePath, ListView<String> playerList) {
        // Need to merge with core to see if this truly works, for now this is a skeleton model
        // ArrayList<String> would be replaced with ArrayList<Player> when we merge
        // PlayerDataStore.getActivePlayers(filePath);" will replace "new ArrayList<>(Arrays.asList("Alex", "Kait", "Sonia", "Caleb"));"
        // Doing this right now so I don't get errors and can work on other things
        //try {
            ArrayList<String> activePlayers = new ArrayList<>(Arrays.asList("Alex", "Kait", "Sonia", "Caleb"));
            playerList.getItems().addAll(activePlayers);
        //} catch (IOException e) {
            System.err.println("Failed to load users");
        //}
    }

    public void getUsername(String username) {
        menuBtn.setText(username);
    }

    public void setTttActivePlayers(int activePlayers) {
        tttActivePlayers.setText("active players: " + String.valueOf(activePlayers));
    }

    public void setRpsActivePlayers(int activePlayers) {
        rpsActivePlayers.setText("active players: " + String.valueOf(activePlayers));
    }

    public void setC4ActivePlayers(int activePlayers) {
        c4ActivePlayers.setText("active players: " + String.valueOf(activePlayers));
    }

    public void setPlayersOnline(int activePlayers) {
        playersOnline.setText("active players: " + String.valueOf(activePlayers));
    }

    public void setLeaderboardBtn(ActionEvent event) {
        Stage stage = (Stage) leaderboardBtn.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/Leaderboard.fxml"),
                    "Resource not found: Leaderboard.fxml")
            );
            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle("Leaderboard");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load Leaderboard UI: " + e.getMessage());
        }
    }
}
