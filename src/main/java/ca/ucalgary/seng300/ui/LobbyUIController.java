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
import javafx.scene.control.*;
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
    private TextField chatBar;

    @FXML
    private ListView<String> chatBox;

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

    private List<String> activeUsernames = new ArrayList<>();

    private Player currentPlayer;

    private static String loggedInPlayer;

    private boolean turnPopupShowing = false;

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

    /**
     * Initializes our current player, all buttons, and handles the search bar input for the user
     */
    @FXML
    public void initialize() {

        // Set the username for the player
        currentPlayer = getCurrentPlayer();

        if (currentPlayer != null) {
            menuBtn.setText(currentPlayer.getUsername());
        }

        // Load active players into main list
        List<Player> active = activePlayers(listOfPlayers);

        // Menu Button set up
        menuBtn.getItems().clear();

        MenuItem viewProfile = new MenuItem("view profile");
        MenuItem backToLogin = new MenuItem("logout");
        MenuItem exit = new MenuItem("exit");

        menuBtn.getItems().addAll(viewProfile, backToLogin, exit);

        // Matchmaking Button set up
        matchmakingBtn.getItems().clear();

        // On mouse clicked twice, get the selected user and load their profile
        listOfPlayers.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedPlayer = listOfPlayers.getSelectionModel().getSelectedItem();
                if (selectedPlayer != null) {
                    listOfPlayers.setVisible(false);

                    loadFXML("ProfileDashboard", menuBtn);
                }
            }
        });

        // Focused property to hide the search box when the user is not clicked/focused on it
        searchBar.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                Platform.runLater(()->{
                    if (!listOfPlayers.isFocused()) {
                        listOfPlayers.setVisible(false);
                    }
                });
            }
        });

        exit.setOnAction(e -> Platform.exit());
        backToLogin.setOnAction(this::backToLogin);
        viewProfile.setOnAction(this::viewProfile);
        leaderboardBtn.setOnAction(e -> showLeaderboard());

        Platform.runLater(this::configureLobbyWindow);
    }

    /**
     * Sends the message entered in the chat bar to the chat box
     * The chat will be prefixed with the current player's username
     *
     * @param event action triggered by pressing enter
     */
    public void sendMessage(ActionEvent event) {
        // Get the user's message and username
        String message = chatBar.getText().trim();
        String username = currentPlayer.getUsername();

        // Display the username on the chat box and scroll once we get to the max size of the box
        if (!message.isEmpty()) {
            chatBox.getItems().add(username + ":" + " " + message);
            chatBar.clear();
            chatBox.scrollTo(chatBox.getItems().size() - 1);
        }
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

    /**
     * Loads a new scene from a specific FXML file and
     * replaces the current stage
     *
     * @param fxmlName the name of the fxml we are loading
     * @param button the button the fxml loading is connected to
     */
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
            stage.show();
        } catch (Exception e) {
            System.err.println("Failed to load " + fxmlName + " UI: " + e.getMessage());
        }
    }

    /**
     * Handles loading back to login scene
     *
     * @param event action triggered when "back to login" is pressed
     */
    public void backToLogin(ActionEvent event) {
        // Set the current players status to false (since they are logging out)
        if (currentPlayer != null) {
            currentPlayer.setStatus(false);
        }
        // Clear the stored username and load the fxml back to login
        loggedInPlayer = null;
        loadFXML("Login", menuBtn);
    }

    /**
     * Handles loading a player's profile
     *
     * @param event action triggered when "view profile" is pressed
     */
    public void viewProfile(ActionEvent event) { loadFXML( "ProfileDashboard", menuBtn);}

    /**
     * Filters active usernames based on the text in the search bar
     * Displays matching results in the plauer list view
     */
    @FXML
    void searchForPlayer() {
        listOfPlayers.getItems().clear();

        listOfPlayers.getItems().addAll(searchList(searchBar.getText(), activeUsernames));

        listOfPlayers.setVisible(true);
        listOfPlayers.setLayoutX(850);
        listOfPlayers.setStyle(
                "-fx-background-color: #d4ffde;" +
                        "-fx-border-radius: 4;" +
                        "-fx-background-radius: 4;"
        );
    }

    /**
     * Returns usernames that match the user's search
     * Each letter in the user's search must appear
     * somewhere in the username for the search list to
     * display it
     *
     * @param searchUsers the text entered in the search bar
     * @param listOfUsers the list of usernames to search
     * @return list of matching usernames
     */
    private List<String> searchList(String searchUsers, List<String> listOfUsers) {
        List<String> searchNames = Arrays.asList(searchUsers.trim().split(" "));

        return listOfUsers.stream().filter(input -> {
            return searchNames.stream().allMatch(word ->
                    input.toLowerCase().contains(word.toLowerCase()));
        }).collect(Collectors.toList());
    }


    /**
     * Loads all players from the data we have stores and
     * fills the ListView with their usernames
     * NOTE: right now it just handles all players and not active ones (will set up in iteration 3)
     *
     * @param playerList the listview of strings that will store all of our active players
     * @return our active players
     */
    public List<Player> activePlayers(ListView<String> playerList) {
        List<Player> result = new ArrayList<>();

        try {
            ArrayList<Player> activePlayers = PlayerDataStore.getAllPlayers();
            playerList.getItems().clear();
            activeUsernames.clear();

            for (Player p : activePlayers) {
                String username = p.getUsername();

                playerList.getItems().add(username);
                activeUsernames.add(username);
                result.add(p);
            }
        } catch (IOException e) {
            System.err.println("Failed to load users");
        }

        return result;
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
        root.setPrefSize(900, 700);
        root.setStyle("-fx-background-color: #0a0a0a;");

        Label titleShadow = new Label("Leaderboard");
        titleShadow.setLayoutX(93); titleShadow.setLayoutY(-30);
        titleShadow.setTextFill(Color.web("#7d51b8"));
        titleShadow.setFont(Font.font("Silom", 100));

        Label title = new Label("Leaderboard");
        title.setLayoutX(100); title.setLayoutY(-30);
        title.setTextFill(Color.web("#a78bfa"));
        title.setFont(Font.font("Silom", 98));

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
        Core.joinQueue("101",GameName, PlayerDataStore.filePath);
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
                        divider2.setVisible(false);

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

    /**
     * Initialize our current player's username
     * @param player our current player
     */
    public void setCurrentPlayer(Player player) {
        this.currentPlayer = player;

        if (player != null) {
            loggedInPlayer = player.getUsername();
            menuBtn.setText(player.getUsername());
        }
    }

    /**
     * Used to return our current players username
     *
     * @return username
     */
    private Player getCurrentPlayer() {
        if (loggedInPlayer != null) {
            try {
                return PlayerDataStore.findPlayerByUsername(loggedInPlayer);
            } catch (Exception e) {
                System.err.println("Failed to restore player");
            }
        }
        return null;
    }

    /**
     * Displays the turn notification popup for a resumable session
     * this popup is only shown from the lobby after a player quits an unfinished game
     * @param sessionId session that can be resumed
     */
    public void showTurnPopup(String sessionId) {
        // Prevents opening another popup if one is already showing, and if session id is invalid
        if (turnPopupShowing || sessionId == null || sessionId.isBlank()) {
            return;
        }
        // flag as active
        turnPopupShowing = true;

        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(
                            getClass().getResource("/ca.ucalgary.seng300/fxml/TurnNotificationPopup.fxml"),
                            "Resource not found: /ca.ucalgary.seng300/fxml/TurnNotificationPopup.fxml"
                    )
            );
            Scene scene = new Scene(loader.load());
            Stage popup = new Stage();
            // make the popup belong to the lobby window
            popup.initOwner(menuBtn.getScene().getWindow());
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.initStyle(StageStyle.UNDECORATED);
            popup.setResizable(false);
            popup.setScene(scene);
            scene.setFill(Color.TRANSPARENT);
            // Get popup controller
            TurnNotificationController controller = loader.getController();
            controller.setLobbyController(this);
            controller.setSessionId(sessionId);
            // reset popup flag once the window closes
            popup.setOnHidden(event -> onTurnPopupClosed());
            popup.show();
        } catch (IOException e) {
            turnPopupShowing = false;
            System.err.println("Failed to load turn notification popup: " + e.getMessage());
        }
    }

    /**
     * Resets the popup tracking flag after the resume popup option is closed
     */
    public void onTurnPopupClosed() {
        turnPopupShowing = false;
    }

    /**
     * Reopens a saved session from the lobby.
     * The session state already exists in Platformcore so this method only
     * loads the correct game and passes the session id to that controller
     * @param sessionId the session to reopen
     */
    public void openSessionFromLobby(String sessionId) {
        // Ignore invalid resume requests
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        PlatformCore platformCore = MainApp.getPlatformCore();
        // Make sure the session still exists before trying to open it
        if (platformCore.getSessionState(sessionId) == null || platformCore.getSessionEngine(sessionId) == null) {
            System.err.println("Cannot resume session: " + sessionId);
            return;
        }
        // Determine which game screen to load based on the session engine
        String gameType = platformCore.getSessionEngine(sessionId).getGameType();
        String fxmlName;
        switch (gameType) {
            case "TicTacToe" -> fxmlName = "TicTacToe";
            case "Connect4" -> fxmlName = "ConnectFour";
            case "RPS" -> fxmlName = "RockPaperScissors";
            default -> {
                // stop if the game type is not supported
                System.err.println("Unsupported game type for resume: " + gameType);
                return;
            }
        }
        Stage stage = (Stage) menuBtn.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(
                            getClass().getResource("/ca.ucalgary.seng300/fxml/" + fxmlName + ".fxml"),
                            "Resource not found: /ca.ucalgary.seng300/fxml/" + fxmlName + ".fxml"
                    )
            );
            // Load the saved game's UI into the main stage
            Scene scene = new Scene(loader.load(), 900, 600);
            stage.setTitle(fxmlName);
            stage.setScene(scene);
            stage.show();
            // Pass the session id into the correct game controller
            // so it can reload the saved state from platformcore
            Object controller = loader.getController();

            if (controller instanceof TicTacToeController ticTacToeController) {
                ticTacToeController.setSessionId(sessionId);
            } else if (controller instanceof ConnectFourUIController connectFourUIController) {
                connectFourUIController.setSessionId(sessionId);
            } else if (controller instanceof RockPaperScissorsController rpsController) {
                rpsController.setSessionId(sessionId);
            }
        } catch (IOException e) {
            System.err.println("Failed to resume session: " + e.getMessage());
        }
    }
}
