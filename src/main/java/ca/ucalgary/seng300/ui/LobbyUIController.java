package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.Leaderboard;
import ca.ucalgary.seng300.service.Matchmaking;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import static ca.ucalgary.seng300.service.PlayerDataStore.findPlayerByUsername;

public class LobbyUIController {

    private static final double LOBBY_BASE_WIDTH = 1150;
    private static final double LOBBY_BASE_HEIGHT = 900;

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
    private ImageView settingsButton;

    @FXML
    private Label playersOnline;

    @FXML
    private Label tttQueueLabel;

    @FXML
    private Label rpsQueueLabel;

    @FXML
    private Label c4QueueLabel;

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

    @FXML
    private StackPane imageCarousel;

    private Timeline carouselTimeline;

    private List<String> activeUsernames = new ArrayList<>();

    private Player currentPlayer;

    private static String loggedInPlayer;

    private ScheduledExecutorService scheduler;

    private volatile boolean turnPopupShowing = false;

    private int lastLobbyChatMessageCount = 0;  // Track last message count for polling
    private final java.util.Set<String> displayedMessages = java.util.Collections.synchronizedSet(new java.util.HashSet<>());  // Track which messages we've displayed
    private int lastChatResponseLength = 0;  // Track last response length to detect chat clears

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
        viewProfile.setStyle("-fx-pref-width: 105; -fx-text-fill: #ffffff");
        MenuItem backToLogin = new MenuItem("logout");
        backToLogin.setStyle("-fx-pref-width: 105; -fx-text-fill: #ffffff");
        MenuItem exit = new MenuItem("exit");
        exit.setStyle("-fx-pref-width: 105; -fx-text-fill: #ffffff");

        menuBtn.getItems().addAll(viewProfile, backToLogin, exit);

        // Matchmaking Button set up
        matchmakingBtn.getItems().clear();

        // On mouse clicked twice, get the selected user and load their profile
        listOfPlayers.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedPlayer = listOfPlayers.getSelectionModel().getSelectedItem();
                if (selectedPlayer != null) {
                    listOfPlayers.setVisible(false);
                    ProfileDashboardController.setUsername(selectedPlayer);
                    loadFXML("ProfileDashboard", 900, 800, menuBtn);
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
        settingsButton.setOnMouseClicked(e -> openSettings());
        
        // Add tooltip to settings button
        Tooltip settingsTooltip = new Tooltip("Settings");
        settingsTooltip.setStyle("-fx-font: 12 Silom; -fx-text-fill: #ffffff;");
        Tooltip.install(settingsButton, settingsTooltip);

        Platform.runLater(this::configureLobbyWindow);

        // Load initial lobby chat messages synchronously, then start polling
        new Thread(() -> {
            loadInitialLobbyChatMessages();

            // Start background polling for queue sizes and lobby chat after initial load
            Platform.runLater(() -> {
                if (scheduler != null && !scheduler.isShutdown()) {
                    scheduler.shutdown();
                }
                scheduler = Executors.newScheduledThreadPool(1);
                scheduler.scheduleAtFixedRate(this::pollAndUpdateQueueSizes, 0, 1500, TimeUnit.MILLISECONDS);
                scheduler.scheduleAtFixedRate(this::pollForPendingQuitPopup, 0 ,1500, TimeUnit.MILLISECONDS);
                scheduler.scheduleAtFixedRate(this::pollAndUpdateLobbyChat, 0, 100, TimeUnit.MILLISECONDS);
            });
        }).start();

        // Build the image carousel below the games
        buildImageCarousel();
    }

    /**
     * Sends the message entered in the chat bar to the server as a global lobby chat message
     * The chat will be prefixed with the current player's username
     *
     * @param event action triggered by pressing enter
     */
    public void sendMessage(ActionEvent event) {
        String message = chatBar.getText().trim();

        if (!message.isEmpty() && currentPlayer != null) {
            String formattedMessage = currentPlayer.getUsername() + ": " + message;

            // Display message locally immediately
            chatBox.getItems().add(formattedMessage);
            displayedMessages.add(formattedMessage);
            chatBox.scrollTo(chatBox.getItems().size() - 1);

            // Send to server
            ClientNetworkingBus client = MainApp.getNetworkingClient();
            new Thread(() -> {
                try {
                    client.SendGlobalLobbyChatMessage(currentPlayer.getPlayerId(), message);
                } catch (Exception e) {
                    System.err.println("Error sending lobby chat message: " + e.getMessage());
                }
            }).start();

            // Clear the input field
            chatBar.clear();
        }
    }

    private void configureLobbyWindow() {
        Stage stage = (Stage) menuBtn.getScene().getWindow();
        stage.setWidth(LOBBY_BASE_WIDTH);
        stage.setHeight(LOBBY_BASE_HEIGHT);
        stage.setResizable(false);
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
    public void loadFXML(String fxmlName, int width, int height, MenuButton button) {
        Stage stage = (Stage) button.getScene().getWindow();
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/" + fxmlName + ".fxml"),
                    "Resource not found: /ca.ucalgary.seng300/fxml/" + fxmlName + ".fxml")
            );

            stage.setMinWidth(width);
            stage.setMinHeight(height);
            stage.setResizable(false);

            Scene scene = new Scene(fxmlLoader.load(), width, height);
            stage.setWidth(width);
            stage.setHeight(height);
            stage.setTitle(fxmlName);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load " + fxmlName + " UI: " + e.getMessage());
        }
    }

    /**
     * Handles loading back to login scene
     *
     * @param event action triggered when "back to login" is pressed
     */
    public void backToLogin(ActionEvent event) {
        // Stop carousel animation to prevent memory leaks
        stopCarousel();

        // Shutdown background scheduler for polling
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }

        // Update player status to offline
        if (currentPlayer != null) {
            currentPlayer.setStatus(false);
        }

        // Reset local client-side chat tracking
        // Server-side chat persists so users see full conversation history on next login
        displayedMessages.clear();
        lastLobbyChatMessageCount = 0;
        lastChatResponseLength = 0;

        // Clear session and navigate to login
        loggedInPlayer = null;
        loadFXML("Login", 900, 600, menuBtn);
    }

    /**
     * Handles loading a player's profile
     *
     * @param event action triggered when "view profile" is pressed
     */
    public void viewProfile(ActionEvent event) {
        MainApp.CurrentPlayer = this.currentPlayer;
        loadFXML( "ProfileDashboard", 900, 800, menuBtn);}

    /**
     * Filters active usernames based on the text in the search bar
     * Displays matching results in the plauer list view
     */
    @FXML
    void searchForPlayer() throws IOException {
        listOfPlayers.getItems().clear();

        listOfPlayers.getItems().addAll(searchList(searchBar.getText(), activeUsernames));

        listOfPlayers.setVisible(true);
        listOfPlayers.setLayoutX(850);
        listOfPlayers.setStyle(
                "-fx-background-color: #1E1B28;" +
                        "-fx-border-radius: 4;" +
                        "-fx-background-radius: 4;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-control-inner-background:  #1E1B28;"
        );

        listOfPlayers.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                String selectedUsername = listOfPlayers.getSelectionModel().getSelectedItem();
                try {
                    MainApp.CurrentPlayer= findPlayerByUsername(selectedUsername);
                    loadFXML( "ProfileDashboard", 900, 800, menuBtn);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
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

    /**
     * Polls backend for current queue sizes and updates the queue labels.
     * Runs continuously in background thread every 1.5 seconds.
     */
    private void pollAndUpdateQueueSizes() {
        try {
            ClientNetworkingBus client = MainApp.getNetworkingClient();

            // Get queue sizes for each game
            String tttQueueStr = client.GetMatchmakingQueueSize("TicTacToe");
            String rpsQueueStr = client.GetMatchmakingQueueSize("RockPaperScissors");
            String c4QueueStr = client.GetMatchmakingQueueSize("ConnectFour");

            int tttQueue = parseInt(tttQueueStr);
            int rpsQueue = parseInt(rpsQueueStr);
            int c4Queue = parseInt(c4QueueStr);

            // Update UI on JavaFX thread
            Platform.runLater(() -> {
                tttQueueLabel.setText(tttQueue + " players queueing");
                rpsQueueLabel.setText(rpsQueue + " players queueing");
                c4QueueLabel.setText(c4Queue + " players queueing");
            });
        } catch (Exception e) {
            // Silently fail - networking may be temporarily unavailable
        }
    }

    /**
     * Polls the server for new global lobby chat messages and updates the UI.
     * Runs periodically on a background thread to maintain real-time chat sync.
     *
     * Detects when chat is cleared by another player's logout and resyncs accordingly.
     */
    private void pollAndUpdateLobbyChat() {
        try {
            ClientNetworkingBus client = MainApp.getNetworkingClient();
            String messages = client.GetGlobalLobbyChatMessages();

            // Handle empty server response
            if (messages == null || messages.trim().isEmpty()) {
                // Detect if another player caused a chat clear
                if (lastChatResponseLength > 0) {
                    lastLobbyChatMessageCount = 0;
                    displayedMessages.clear();
                }
                lastChatResponseLength = 0;
                return;
            }

            // Parse pipe-delimited messages
            String[] messageArray = messages.split("\\|");
            List<String> validMessages = new ArrayList<>();
            for (String msg : messageArray) {
                String trimmed = msg.trim();
                if (!trimmed.isEmpty()) {
                    validMessages.add(trimmed);
                }
            }

            final int currentMessageCount = validMessages.size();
            int currentResponseLength = messages.length();

            // Detect chat clear from other player logout and resync
            if (lastChatResponseLength > currentResponseLength + 50 && currentMessageCount < lastLobbyChatMessageCount) {
                lastLobbyChatMessageCount = 0;
                displayedMessages.clear();
            }
            lastChatResponseLength = currentResponseLength;

            // Update UI if new messages arrived
            if (currentMessageCount > lastLobbyChatMessageCount) {
                final List<String> finalValidMessages = validMessages;
                final int previousCount = lastLobbyChatMessageCount;

                Platform.runLater(() -> {
                    // Add new messages not yet displayed, preventing duplicates
                    for (int i = previousCount; i < finalValidMessages.size(); i++) {
                        String newMsg = finalValidMessages.get(i);
                        if (!displayedMessages.contains(newMsg)) {
                            chatBox.getItems().add(newMsg);
                            displayedMessages.add(newMsg);
                        }
                    }
                    // Auto-scroll to latest message
                    if (chatBox.getItems().size() > 0) {
                        chatBox.scrollTo(chatBox.getItems().size() - 1);
                    }

                    // Update counter after UI updates complete
                    lastLobbyChatMessageCount = currentMessageCount;
                });
            }
        } catch (Exception e) {
            System.err.println("Error polling lobby chat: " + e.getMessage());
        }
    }

    /**
     * Polls for a pending quit state belonging to the current player
     * if found it opens the resume/dismiss popup in the lobby
     */
    private void pollForPendingQuitPopup() {
        try {
            // Do nothing if no player is loaded or popup is already on screen
            if (currentPlayer == null || turnPopupShowing) {
                return;
            }
            ClientNetworkingBus client = MainApp.getNetworkingClient();
            String sessionId = client.GetSessionID(currentPlayer.getPlayerId());

            // Ignore empty or invaild session ids
            if (sessionId == null || sessionId.isBlank() || sessionId.equals("0")) {
                return;
            }
            String quitStatus = client.GetQuitStatus(sessionId, currentPlayer.getPlayerId());
            // Show the popup only when this player is the one who quit
            if ("QUIT_PENDING_SELF".equals(quitStatus)) {
                Platform.runLater(() -> showTurnPopup(sessionId));
            }
        } catch (Exception e) {
        }
    }

    /**
     * Loads the chat history when the lobby UI first opens.
     * Retrieves all messages from the server and populates the chat box.
     * Runs on background thread to avoid blocking UI initialization.
     */
    private void loadInitialLobbyChatMessages() {
        try {
            ClientNetworkingBus client = MainApp.getNetworkingClient();
            String messages = client.GetGlobalLobbyChatMessages();

            if (messages == null || messages.trim().isEmpty()) {
                lastLobbyChatMessageCount = 0;
                return;
            }

            // Parse pipe-delimited messages
            String[] messageArray = messages.split("\\|");
            List<String> validMessages = new ArrayList<>();
            for (String msg : messageArray) {
                String trimmed = msg.trim();
                if (!trimmed.isEmpty()) {
                    validMessages.add(trimmed);
                }
            }

            final List<String> finalMessages = validMessages;
            Platform.runLater(() -> {
                chatBox.getItems().clear();
                displayedMessages.clear();
                for (String message : finalMessages) {
                    chatBox.getItems().add(message);
                    displayedMessages.add(message);
                }
                if (!finalMessages.isEmpty()) {
                    chatBox.scrollTo(chatBox.getItems().size() - 1);
                }
            });

            lastLobbyChatMessageCount = validMessages.size();
        } catch (Exception e) {
            System.err.println("Error loading initial lobby chat messages: " + e.getMessage());
            lastLobbyChatMessageCount = 0;
        }
    }

    /**
     * Safely parse queue size string to integer.
     */
    private int parseInt(String value) {
        try {
            if (value == null) {
                return 0;
            }
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void showLeaderboard() {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        AnchorPane root = new AnchorPane();
        root.setPrefSize(900, 700);
        root.setStyle("-fx-background-color:  #16141C;");

        Rectangle titleBg = new Rectangle(300, 45);
        titleBg.setLayoutX(285); titleBg.setLayoutY(33);
        titleBg.setFill(Color.web("#a78bfa"));
        titleBg.setStroke(Color.web("#16141C"));
        titleBg.setStrokeWidth(1);
        titleBg.setArcWidth(6);
        titleBg.setArcHeight(6);

        Label title = new Label("Leaderboard");
        title.setLayoutX(285); title.setLayoutY(33);
        title.setPrefWidth(300); title.setPrefHeight(45);
        title.setAlignment(Pos.CENTER);
        title.setTextFill(Color.web("#0a0a0a"));
        title.setFont(Font.font("Silom", 26));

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


        leaderboardList.setLayoutX(217); leaderboardList.setLayoutY(110);
        leaderboardList.setPrefSize(446, 468);
        leaderboardList.setStyle("-fx-background-color: #1E1B28;" +
                "-fx-control-inner-background: #1E1B28;" +
                "-fx-border-color:  #342D47; " +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;" +
                "-fx-table-header-border-color: #342D47;" +
                "-fx-faint-focus-colour: transparent;");

        Button backBtn = new Button("Back");
        backBtn.setLayoutX(400); backBtn.setLayoutY(600);
        backBtn.setPrefSize(80, 35);
        backBtn.setTextFill(Color.web("#0a0a0a"));
        backBtn.setStyle("-fx-background-color: #a78bfa;" +
                "-fx-border-color: #a78bfa; " +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;");
        backBtn.setFont(Font.font("Silom", 16));
        backBtn.setOnAction(e -> popup.close());

        root.getChildren().addAll(titleBg, title, leaderboardList, backBtn);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        popup.setScene(scene);

        popup.setOnShown(e -> {
            leaderboardList.lookup(".column-header-background").setStyle(
                    "-fx-background-color: #16141C;"
            );
            leaderboardList.lookupAll(".column-header").forEach(node ->
                    node.setStyle("-fx-background-color: #16141C; -fx-size: 1;")
            );
            leaderboardList.lookupAll(".label").forEach(node ->
                    node.setStyle(
                            "-fx-text-fill: #a78bfa; -fx-font-family: Silom;"
                    )
            );
        });

        popup.show();
    }

    private void openSettings() {
        try {
            Stage settingsStage = new Stage();
            settingsStage.initModality(Modality.APPLICATION_MODAL);
            settingsStage.initStyle(StageStyle.UNDECORATED);
            settingsStage.initOwner(settingsButton.getScene().getWindow());

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ca.ucalgary.seng300/fxml/Settings.fxml"));
            
            if (loader.getLocation() == null) {
                System.err.println("Resource not found: /ca.ucalgary.seng300/fxml/Settings.fxml");
                return;
            }

            VBox root = loader.load();
            SettingsController controller = loader.getController();
            controller.setLobbyController(this);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            settingsStage.setScene(scene);
            settingsStage.setWidth(450);
            settingsStage.setHeight(620);
            settingsStage.setResizable(false);

            // Center the window
            double centerXPosition = settingsButton.getScene().getWindow().getX() 
                    + settingsButton.getScene().getWindow().getWidth() / 2 - 225;
            double centerYPosition = settingsButton.getScene().getWindow().getY() 
                    + settingsButton.getScene().getWindow().getHeight() / 2 - 310;

            settingsStage.setX(centerXPosition);
            settingsStage.setY(centerYPosition);

            settingsStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void updateUsernameDisplay(String newUsername) {
        menuBtn.setText(newUsername);
    }

    // Queue for Matchmaking Function
    private void QueueForMatchmaking(String GameName) throws IOException {
        ClientNetworkingBus Client = MainApp.getNetworkingClient();
        Client.JoinQueue(currentPlayer.getPlayerId(),GameName);
        // Make the queueing thing queue
        String fxmlName = GameName.replace(" ", "");
        showMatchmaking(GameName, fxmlName);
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
        title.setTextFill(Color.web("#d3ffde"));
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
        queueCount.setTextFill(Color.web("#d3ffde"));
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
        timerLabel.setTextFill(Color.web("#d3ffde"));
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

        ClientNetworkingBus Client = MainApp.getNetworkingClient();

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
        queueCount.setText(String.valueOf(Client.GetMatchmakingQueueSize(gameName)));

        final boolean[] hasTransitioned = {false};
        final Timeline[] matchPollingRef = new Timeline[1];

        Timeline matchPolling = new Timeline(
                new KeyFrame(Duration.millis(250), e -> {
                    if (hasTransitioned[0]) {
                        return;
                    }

                    queueCount.setText(String.valueOf(Client.GetMatchmakingQueueSize(gameName)));

                    String matchType = Client.getMatchmakingLastMatchType(gameName);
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
                        gameFound.setTextFill(Color.web("#d3ffde"));
                        gameFound.setFont(Font.font("Silom", 50));
                        root.getChildren().add(gameFound);

                        PauseTransition showFoundDelay =
                                new PauseTransition(Duration.seconds(2));

                        showFoundDelay.setOnFinished(ev -> {
                            popup.close();
                            gameFound.setVisible(false);

                            // Custom Size for Connect4 game and default for others is 900x600
                            int width;
                            int height;

                            if (fxmlName.equals("ConnectFour")) {
                                width = 900;
                                height = 800;
                            } else {
                                width = 900;
                                height = 600;
                            }
                            loadFXML(fxmlName, width, height, menuBtn);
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
            Client.LeaveQueue(currentPlayer.getPlayerId(), gameName);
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

        Stage parentWindow = (Stage) menuBtn.getScene().getWindow();
        popup.setX(parentWindow.getX() + (parentWindow.getWidth() - 510) / 2);
        popup.setY(parentWindow.getY() + (parentWindow.getHeight() - 450) / 2);

        popup.show();
    }

    /**
     * Opens the turn notification popup for a pending session
     * @param sessionId session the player may resume or dismiss
     */
    public void showTurnPopup(String sessionId) {
        if (turnPopupShowing) {
            return;
        }
        try {
            //
            turnPopupShowing = true;

            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                    getClass().getResource("/ca.ucalgary.seng300/fxml/TurnNotificationPopup.fxml"),
                    "Resource not found: /ca.ucalgary.seng300/fxml/TurnNotificationPopup.fxml"
            ));
            // build the popup scene and get its controller
            Scene scene = new Scene(loader.load());
            TurnNotificationController controller = loader.getController();
            controller.setSessionId(sessionId);
            controller.setLobbyController(this);

            // create the popup window
            Stage popup = new Stage();
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.initStyle(StageStyle.UNDECORATED);
            popup.initOwner(menuBtn.getScene().getWindow());
            popup.setScene(scene);
            popup.setOnHidden(e -> turnPopupShowing = false);

            // center the popup over the current lobby window
            Stage parentWindow = (Stage) menuBtn.getScene().getWindow();
            popup.setX(parentWindow.getX() + (parentWindow.getWidth() - 280) / 2);
            popup.setY(parentWindow.getY() + (parentWindow.getHeight() - 250) / 2);
            popup.show();
        } catch (Exception e) {
            turnPopupShowing = false;
            System.err.println("Failed to load turn popup UI: " + e.getMessage());
        }
    }

    /**
     * Resumes a pending game and reopens the correct game UI
     * @param sessionId session to resume
     */
    public void resumePendingGame(String sessionId) {
        // Do nothing if lobby doesn't know player
        if (currentPlayer == null || sessionId == null || sessionId.isBlank()) {
            return;
        }
        ClientNetworkingBus client = MainApp.getNetworkingClient();
        boolean resumed = client.ResumeQuit(sessionId, currentPlayer.getPlayerId());
        // clear the popup state now that the player has made a choice
        turnPopupShowing = false;

        // stop if the server rejected the resume request
        if (!resumed) {
            return;
        }
        String gameType = client.GetGameType(sessionId);
        // cannot reopen without a valid game type
        if (gameType == null || gameType.isBlank()) {
            return;
        }
        // reopen the matching game UI for the resumed session
        if ("TicTacToe".equals(gameType)) {
            loadFXML("TicTacToe", 900, 600, menuBtn);
        } else if ("RPS".equals(gameType)) {
            loadFXML("RockPaperScissors", 900, 600, menuBtn);
        } else if ("Connect4".equals(gameType)) {
            loadFXML("ConnectFour", 900, 800, menuBtn);
        }
    }

    /**
     * Dismisses a pending game and leaves the player in the lobby
     * @param sessionId session to dismiss
     */
    public void dismissPendingGame(String sessionId) {
        // no current player loaded
        if (currentPlayer == null) {
            return;
        }
        // tell the server to finalize the pending quit as a forfeit
        ClientNetworkingBus client = MainApp.getNetworkingClient();
        client.DismissQuit(sessionId, currentPlayer.getPlayerId());
        turnPopupShowing = false;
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
            MainApp.CurrentPlayer = player;
        }
    }

    /**
     * Used to return our current players username
     *
     * @return username
     */
    public static Player getCurrentPlayer() {
        if (loggedInPlayer != null) {
            try {
                return findPlayerByUsername(loggedInPlayer);
            } catch (Exception e) {
                System.err.println("Failed to restore player");
            }
        }
        return null;
    }

    /**
     * Builds and initializes the image carousel with auto-play animation.
     * Images are loaded from the /images/ directory.
     */
    private void buildImageCarousel() {
        if (imageCarousel == null) return;
        
        String[] imagePaths = {
                "/ca.ucalgary.seng300/images/Banner1.png",
                "/ca.ucalgary.seng300/images/Banner2.png",
                "/ca.ucalgary.seng300/images/Banner3.png"
        };

        List<ImageView> views = new ArrayList<>();
        for (String path : imagePaths) {
            var url = getClass().getResource(path);
            if (url == null) continue;
            ImageView iv = new ImageView(new Image(url.toExternalForm()));
            iv.setPreserveRatio(true);
            iv.setSmooth(true);
            iv.fitWidthProperty().bind(imageCarousel.widthProperty());
            iv.setFitHeight(250);
            iv.setOpacity(0.0);
            views.add(iv);
        }
        if (views.isEmpty()) return;

        imageCarousel.layoutBoundsProperty().addListener((obs, o, n) -> {
            javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(n.getWidth(), n.getHeight());
            imageCarousel.setClip(clip);
        });

        imageCarousel.getChildren().addAll(views);
        views.get(0).setOpacity(1.0);

        final int[] currentIndex = {0};
        carouselTimeline = new Timeline(new KeyFrame(Duration.seconds(5), e -> {
            int nextIndex = (currentIndex[0] + 1) % views.size();
            ImageView current = views.get(currentIndex[0]);
            ImageView next    = views.get(nextIndex);

            double width = imageCarousel.getWidth();
            next.setTranslateX(width);
            next.setOpacity(1.0);

            TranslateTransition slideOut = new TranslateTransition(Duration.millis(500), current);
            slideOut.setFromX(0);
            slideOut.setToX(-width);

            TranslateTransition slideIn = new TranslateTransition(Duration.millis(500), next);
            slideIn.setFromX(width);
            slideIn.setToX(0);

            ParallelTransition slide = new ParallelTransition(slideOut, slideIn);
            slide.setOnFinished(ev -> {
                current.setOpacity(0.0);
                current.setTranslateX(0);
            });
            slide.play();

            currentIndex[0] = nextIndex;
        }));
        carouselTimeline.setCycleCount(Timeline.INDEFINITE);
        carouselTimeline.play();
    }

    /**
     * Stops the carousel timeline to prevent resource leaks.
     * Call this when the lobby is being closed/hidden.
     */
    private void stopCarousel() {
        if (carouselTimeline != null) {
            carouselTimeline.stop();
            carouselTimeline = null;
        }
    }
}

