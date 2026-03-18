package ca.ucalgary.seng300.ClientUI;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;

import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.StageStyle;

import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Rectangle;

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
        MenuItem backToLogin = new MenuItem("back to login");
        MenuItem exit = new MenuItem("exit");

        menuBtn.getItems().addAll(viewProfile, backToLogin, exit);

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

        randomGame.setOnAction(e -> showMatchmaking("RANDOM GAME"));
        ticTacToe.setOnAction(e -> showMatchmaking("TIC-TAC-TOE"));
        rockPaperScissors.setOnAction(e -> showMatchmaking("ROCK, PAPER, SCISSOR"));
        connect4.setOnAction(e -> showMatchmaking("CONNECT 4"));
        exit.setOnAction(e -> Platform.exit());
        ticTacToe.setOnAction(this::openTicTacToe);
        connect4.setOnAction(this::openConnect4);
        rockPaperScissors.setOnAction(this::openRockPaperScissors);
        backToLogin.setOnAction(this::backToLogin);
        viewProfile.setOnAction(this::viewProfile);
        leaderboardBtn.setOnAction(e -> showLeaderboard());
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

    public void backToLogin(ActionEvent event) { loadFXML("Login", menuBtn); }

    public void viewProfile(ActionEvent event) { loadFXML( "Profile", menuBtn);}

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

    public void clickLeaderboardBtn(ActionEvent event) {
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

    private void showLeaderboard() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        AnchorPane root = new AnchorPane();
        root.setPrefSize(900, 600);
        root.setStyle("-fx-background-color: #0a0a0a;");

        Label titleShadow = new Label("Leaderboard");
        titleShadow.setLayoutX(258); titleShadow.setLayoutY(16);
        titleShadow.setTextFill(Color.web("#7d51b8"));
        titleShadow.setFont(Font.font("Silom", 55));

        Label title = new Label("Leaderboard");
        title.setLayoutX(264); title.setLayoutY(14);
        title.setPrefWidth(373);
        title.setTextFill(Color.web("#a78bfa"));
        title.setFont(Font.font("Silom", 53));

        ListView<String> leaderboardList = new ListView<>();
        leaderboardList.setLayoutX(217); leaderboardList.setLayoutY(72);
        leaderboardList.setPrefSize(446, 468);
        leaderboardList.setStyle("-fx-background-color: #d4ffde6e; -fx-border-color: #d4ffde; -fx-border-width: 5;");

        Button backBtn = new Button("Back");
        backBtn.setLayoutX(347); backBtn.setLayoutY(547);
        backBtn.setPrefSize(201, 29);
        backBtn.setTextFill(Color.web("#a78bfa"));
        backBtn.setStyle("-fx-background-color: #d4ffde;");
        backBtn.setFont(Font.font("Silom", 22));
        backBtn.setOnAction(e -> popup.close());

        root.getChildren().addAll(titleShadow, title, leaderboardList, backBtn);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        popup.setScene(scene);
        popup.show();
    }

    private void showMatchmaking(String gameName) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        AnchorPane root = new AnchorPane();
        root.setPrefSize(510, 450);
        root.setStyle(
                "-fx-background-color: #0a0a0a;" +
                        "-fx-border-color: #a78bfa;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        // "MATCHMAKING" title — bold, underlined
        Label title = new Label("MATCHMAKING");
        title.setLayoutX(0); title.setLayoutY(22);
        title.setPrefWidth(510);
        title.setAlignment(Pos.CENTER);
        title.setTextFill(Color.web("#28c840"));
        title.setFont(Font.font("Silom", FontWeight.BOLD, 28));
        title.setUnderline(true);

        // Game name
        Label gameNameLabel = new Label(gameName);
        gameNameLabel.setLayoutX(0); gameNameLabel.setLayoutY(65);
        gameNameLabel.setPrefWidth(510);
        gameNameLabel.setAlignment(Pos.CENTER);
        gameNameLabel.setTextFill(Color.web("#a78bfa"));
        gameNameLabel.setFont(Font.font("Silom", 18));

        // Queue count number
        Label queueCount = new Label("0");
        queueCount.setLayoutX(0); queueCount.setLayoutY(110);
        queueCount.setPrefWidth(510);
        queueCount.setAlignment(Pos.CENTER);
        queueCount.setTextFill(Color.web("#28c840"));
        queueCount.setFont(Font.font("Silom", 80));

        // "players in queue" sub-label
        Label queueSubLabel = new Label("players in queue");
        queueSubLabel.setLayoutX(0); queueSubLabel.setLayoutY(205);
        queueSubLabel.setPrefWidth(510);
        queueSubLabel.setAlignment(Pos.CENTER);
        queueSubLabel.setTextFill(Color.web("#a78bfa"));
        queueSubLabel.setFont(Font.font("Silom", 16));

        // Timer
        Label timerLabel = new Label("00:00");
        timerLabel.setLayoutX(0); timerLabel.setLayoutY(255);
        timerLabel.setPrefWidth(510);
        timerLabel.setAlignment(Pos.CENTER);
        timerLabel.setTextFill(Color.web("#28c840"));
        timerLabel.setFont(Font.font("Silom", 56));

        // "time in queue" sub-label
        Label timerSubLabel = new Label("time in queue");
        timerSubLabel.setLayoutX(0); timerSubLabel.setLayoutY(325);
        timerSubLabel.setPrefWidth(510);
        timerSubLabel.setAlignment(Pos.CENTER);
        timerSubLabel.setTextFill(Color.web("#a78bfa"));
        timerSubLabel.setFont(Font.font("Silom", 14));

        // Leave Queue button
        Button leaveBtn = new Button("Leave Queue");
        leaveBtn.setLayoutX(165); leaveBtn.setLayoutY(385);
        leaveBtn.setPrefSize(180, 38);
        leaveBtn.setTextFill(Color.web("#ff6b6b"));
        leaveBtn.setStyle(
                "-fx-background-color: #3a0a0a;" +
                        "-fx-border-color: #ff6b6b;" +
                        "-fx-border-radius: 4;" +
                        "-fx-background-radius: 4;"
        );
        leaveBtn.setFont(Font.font("Silom", 15));

        // Timer logic
        int[] elapsed = {0};
        Timeline timer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    elapsed[0]++;
                    timerLabel.setText(String.format("%02d:%02d",
                            elapsed[0] / 60, elapsed[0] % 60));
                })
        );
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();

        // Leave button stops timer and closes popup
        leaveBtn.setOnAction(e -> {
            timer.stop();
            popup.close();
        });

        // Divider below game name
        Rectangle divider1 = new Rectangle(400, 2);
        divider1.setLayoutX(55); divider1.setLayoutY(100);
        divider1.setFill(Color.web("#a78bfa"));
        divider1.setOpacity(0.5);

        // Divider below queue count
        Rectangle divider2 = new Rectangle(400, 2);
        divider2.setLayoutX(55); divider2.setLayoutY(242);
        divider2.setFill(Color.web("#a78bfa"));
        divider2.setOpacity(0.5);

        // Divider above leave button
        Rectangle divider3 = new Rectangle(400, 2);
        divider3.setLayoutX(55); divider3.setLayoutY(360);
        divider3.setFill(Color.web("#a78bfa"));
        divider3.setOpacity(0.5);

        root.getChildren().addAll(title, gameNameLabel,
                divider1,
                queueCount, queueSubLabel,
                divider2,
                timerLabel, timerSubLabel,
                divider3,
                leaveBtn);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        popup.setScene(scene);
        popup.show();
    }
}
