package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.Leaderboard;
import ca.ucalgary.seng300.service.Matchmaking;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class LobbyUIController {

    private static final double LOBBY_BASE_WIDTH = 1280.0;
    private static final double LOBBY_BASE_HEIGHT = 800.0;

    @FXML
    private AnchorPane lobbyRoot;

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
    private Label SearchingTime;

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

    // Functions
    @FXML
    private void QueueForTicTacToe(MouseEvent event) throws IOException {
        QueueForMatchmaking("TicTacToe");
    }
    @FXML
    private void QueueForConnectFour(MouseEvent event) throws IOException {
        QueueForMatchmaking("ConnectFour");
    }
    @FXML
    private void QueueForRockPaperScissors(MouseEvent event) throws IOException {
        QueueForMatchmaking("Rock Paper Scissors");
    }


    //TESTING
    ArrayList<String> names = new ArrayList<>(Arrays.asList("Alex", "Sonia", "Kait"));

    ArrayList<String> tttPlayersNames = new ArrayList<>(Arrays.asList("Alex" , "Sonia", "Kait"));

    ArrayList<String> c4PlayersNames = new ArrayList<>(Arrays.asList("Alex", "Kait"));

    ArrayList<String> rpsPlayersNames = new ArrayList<>(Arrays.asList("Alex", "Kait", "Sonia", "Caleb"));

    @FXML
    public void initialize() {

        //TESTING
        Player player = new Player(102);

        // Menu Button set up
        menuBtn.getItems().clear();

        MenuItem viewProfile = new MenuItem("view profile");
        MenuItem backToLogin = new MenuItem("back to login");
        MenuItem exit = new MenuItem("exit");

        menuBtn.getItems().addAll(viewProfile, backToLogin, exit);

        // Matchmaking Button set up
        matchmakingBtn.getItems().clear();

        //MenuItem randomGame = new MenuItem("RANDOM GAME");
        //MenuItem ticTacToe = new MenuItem("TIC-TAC-TOE");
        //MenuItem rockPaperScissors = new MenuItem("ROCK, PAPER, SCISSORS");
        //MenuItem connect4 = new MenuItem("CONNECT 4");

        //matchmakingBtn.getItems().addAll(randomGame, ticTacToe, rockPaperScissors, connect4);

        //TESTING
        listOfPlayers.getItems().addAll(names);
        tttPlayers.getItems().addAll(tttPlayersNames);
        rpsPlayers.getItems().addAll(rpsPlayersNames);
        c4Players.getItems().addAll(c4PlayersNames);
        getUsername(player);

        //ticTacToe.setOnAction(this::openTicTacToe);
        //rockPaperScissors.setOnAction(e -> showMatchmaking("ROCK, PAPER, SCISSOR"));
        //connect4.setOnAction(e -> showMatchmaking("CONNECT 4"));
        exit.setOnAction(e -> Platform.exit());
        backToLogin.setOnAction(this::backToLogin);
        viewProfile.setOnAction(this::viewProfile);
        leaderboardBtn.setOnAction(e -> showLeaderboard());

        Platform.runLater(this::configureLobbyWindow);
    }

    private void configureLobbyWindow() {
        Stage stage = (Stage) menuBtn.getScene().getWindow();
        stage.setMinWidth(LOBBY_BASE_WIDTH);
        stage.setMinHeight(LOBBY_BASE_HEIGHT);
        stage.setResizable(true);

        updateLobbyScale(stage.getWidth(), stage.getHeight());

        stage.widthProperty().addListener((obs, oldValue, newValue) ->
                updateLobbyScale(newValue.doubleValue(), stage.getHeight())
        );
        stage.heightProperty().addListener((obs, oldValue, newValue) ->
                updateLobbyScale(stage.getWidth(), newValue.doubleValue())
        );
    }

    private void updateLobbyScale(double stageWidth, double stageHeight) {
        double scale = Math.min(stageWidth / LOBBY_BASE_WIDTH, stageHeight / LOBBY_BASE_HEIGHT);

        lobbyRoot.setScaleX(scale);
        lobbyRoot.setScaleY(scale);

        double scaledWidth = LOBBY_BASE_WIDTH * scale;
        double scaledHeight = LOBBY_BASE_HEIGHT * scale;
        lobbyRoot.setTranslateX((stageWidth - scaledWidth) / 2);
        lobbyRoot.setTranslateY((stageHeight - scaledHeight) / 2);
    }

    public void loadFXML(String fxmlName, MenuButton button) {
        Stage stage = (Stage) button.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/" + fxmlName + ".fxml"),
                "Resource not found: /ca.ucalgary.seng300/fxml/" + fxmlName + ".fxml")
            );

            // Clear lobby-specific window constraints before switching scenes.
            stage.setMinWidth(0);
            stage.setMinHeight(0);

            Scene scene = new Scene(fxmlLoader.load(), 900, 600);
            stage.setTitle(fxmlName);
            stage.setScene(scene);
            stage.setWidth(900);
            stage.setHeight(600);
            stage.show();
        } catch (Exception e) {
            System.err.println("Failed to load " + fxmlName + " UI: " + e.getMessage());
        }
    }

    public void backToLogin(ActionEvent event) { loadFXML("Login", menuBtn); }

    public void viewProfile(ActionEvent event) { loadFXML( "Profile", menuBtn);}

    @FXML
    void searchForPlayer(javafx.scene.input.KeyEvent event) {
        listOfPlayers.getItems().clear();
        listOfPlayers.getItems().addAll(searchList(searchBar.getText(), names));

        listOfPlayers.setVisible(true);
        listOfPlayers.setLayoutX(850);
        listOfPlayers.setStyle(
                "-fx-background-color: #d4ffde;" +
                        "-fx-border-radius: 4;" +
                        "-fx-background-radius: 4;"
        );
    }

    private List<String> searchList(String searchUsers, List<String> listOfUsers) {
        List<String> searchNames = Arrays.asList(searchUsers.trim().split(" "));

        return listOfUsers.stream().filter(input -> {
            return searchNames.stream().allMatch(word ->
                    input.toLowerCase().contains(word.toLowerCase()));
        }).collect(Collectors.toList());
    }


    public void activePlayers(String filePath, ListView<String> playerList) {
        try {
            ArrayList<Player> activePlayers = PlayerDataStore.getActivePlayers(filePath);
            playerList.getItems().addAll(String.valueOf(activePlayers));
        } catch (IOException e) {
            System.err.println("Failed to load users");
        }
    }

    public void getUsername(Player player) {
        String username = player.getUsername();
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

        //start of Vipula's changes
        TableView<Player> leaderboardList = new TableView<>();
        Text errorMessage = new Text ("Player Rankings Currently Unavailable");
        leaderboardList.setPlaceholder(errorMessage);
        leaderboardList.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        leaderboardList.setItems(Leaderboard.getTopPlayersByRank());
        TableColumn<Player, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        TableColumn<Player, Integer> mmrCol = new TableColumn<>("MMR");
        mmrCol.setCellValueFactory(new PropertyValueFactory<>("globalMMR"));
        TableColumn<Player, String> rankCol = new TableColumn<>("Player Rank");
        rankCol.setCellValueFactory(new PropertyValueFactory<>("globalRank"));
        leaderboardList.getColumns().setAll(usernameCol, mmrCol, rankCol);
        //end Vipula's changes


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

    // Queue for Matchmaking Function
    private void QueueForMatchmaking(String GameName) throws IOException {
        PlatformCore Core = MainApp.getPlatformCore();
        Core.joinQueue("101",GameName, "src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json"); // change this later, I guess?
        // Make the queueing thing queue
        String fxmlName = GameName.replace(" ", "");
        showMatchmaking(GameName, fxmlName);
    }

    // implement later
    public void StartGame(String GameName) {

    }

    private void showMatchmaking(String gameName, String fxmlName) {

        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);
        popup.initOwner(menuBtn.getScene().getWindow());

        AnchorPane root = new AnchorPane();
        root.setPrefSize(510, 450);
        root.setStyle(
                "-fx-background-color: #0a0a0a;" +
                        "-fx-border-color: #a78bfa;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        // Title
        Label title = new Label("MATCHMAKING");
        title.setLayoutX(0); title.setLayoutY(3);
        title.setPrefWidth(510);
        title.setAlignment(Pos.CENTER);
        title.setTextFill(Color.web("#28c840"));
        title.setFont(Font.font("Silom", FontWeight.BOLD, 45));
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
        queueCount.setFont(Font.font("Silom", 65));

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

        Scene scene = new Scene(root);
        popup.setScene(scene);

        PlatformCore core = MainApp.getPlatformCore();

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

        // Keep queue count in sync with backend state.
        queueCount.setText(String.valueOf(core.getMatchmakingQueueSize(gameName)));

        final boolean[] hasTransitioned = {false};
        final Timeline[] matchPollingRef = new Timeline[1];

        Timeline matchPolling = new Timeline(
                new KeyFrame(Duration.millis(250), e -> {
                    if (hasTransitioned[0]) {
                        return;
                    }

                    queueCount.setText(String.valueOf(core.getMatchmakingQueueSize(gameName)));

                    String matchType = core.getMatchmakingLastMatchType(gameName);
                    if (Matchmaking.MATCH_TYPE_REAL_PLAYER.equals(matchType)
                            || Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL.equals(matchType)) {
                        hasTransitioned[0] = true;

                        // Stop live updates once backend confirms a match outcome.
                        timer.stop();
                        if (matchPollingRef[0] != null) {
                            matchPollingRef[0].stop();
                        }

                        queueCount.setVisible(false);
                        queueSubLabel.setVisible(false);
                        timerLabel.setVisible(false);
                        timerSubLabel.setVisible(false);
                        leaveBtn.setVisible(false);

                        Label gameFound = new Label("MATCH FOUND");
                        gameFound.setLayoutX(0); gameFound.setLayoutY(205);
                        gameFound.setPrefWidth(510);
                        gameFound.setAlignment(Pos.CENTER);
                        gameFound.setTextFill(Color.web("#a78bfa"));
                        gameFound.setFont(Font.font("Silom", 50));
                        root.getChildren().add(gameFound);

                        PauseTransition showFoundDelay =
                                new PauseTransition(Duration.seconds(2));

                        showFoundDelay.setOnFinished(ev -> {
                            popup.close();
                            gameFound.setVisible(false);
                            loadFXML(fxmlName, menuBtn);
                        });

                        showFoundDelay.play();
                    }
                })
        );
            matchPollingRef[0] = matchPolling;
        matchPolling.setCycleCount(Animation.INDEFINITE);
        matchPolling.play();

        leaveBtn.setOnAction(e -> {
            timer.stop();
            matchPolling.stop();
            popup.close();
        });

        popup.setOnHidden(e -> {
            timer.stop();
            matchPolling.stop();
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

        scene.setFill(Color.TRANSPARENT);
        popup.setScene(scene);
        popup.show();
    }

    // Searching ANimation Thingy
    private void startSearchingAnimation(String gameName, String fxmlName) {
        PlatformCore core = MainApp.getPlatformCore();

        // Searching for a Game basetext
        SearchingTime.setVisible(true);
        String baseText = "Searching for a game";
        int[] dots = {0};

        final Timeline searchingAnimation = new Timeline();
        searchingAnimation.getKeyFrames().add(
                new KeyFrame(Duration.seconds(0.5), e -> {
                    String matchType = core.getMatchmakingLastMatchType(gameName);
                    if (Matchmaking.MATCH_TYPE_REAL_PLAYER.equals(matchType)
                            || Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL.equals(matchType)) {
                        searchingAnimation.stop();
                        SearchingTime.setText("GAME FOUND");

                        PauseTransition transitionDelay = new PauseTransition(Duration.seconds(1.2));
                        transitionDelay.setOnFinished(done -> loadFXML(fxmlName, menuBtn));
                        transitionDelay.play();
                        return;
                    }

                    // Kinda Complicated for a searching text thingy, but it adds dots basically
                    dots[0] = (dots[0] + 1) % 4;
                    StringBuilder text = new StringBuilder(baseText);
                    for (int i = 0; i < dots[0]; i++) {
                        text.append(".");
                    }

                    // Set Searching Text
                    SearchingTime.setText(text.toString());
                })
        );

        // Play Queueing Animation
        searchingAnimation.setCycleCount(Animation.INDEFINITE);
        searchingAnimation.play();
    }

}
