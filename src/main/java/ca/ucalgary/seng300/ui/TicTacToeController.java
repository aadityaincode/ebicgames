
package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.TTTGameEngine;
import ca.ucalgary.seng300.game.state.TTTGameState;
import ca.ucalgary.seng300.service.network.NetworkingClient;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class TicTacToeController {
    // Utility to get the current focused Stage
    private static Stage getCurrentStage() {
        for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
            if (w instanceof Stage s && s.isShowing() && s.isFocused()) {
                return s;
            }
        }
        // fallback: any showing stage
        for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
            if (w instanceof Stage s && s.isShowing()) {
                return s;
            }
        }
        return null;
    }
    private TTTGameEngine engine;
    private TTTGameState gameState;
    private Player player1;
    private Player player2;
    private Map<Button, String> buttonMoveMap;
    Button[] Buttons;
    @FXML private Button quitGameButton;
    @FXML private AnchorPane background;
    @FXML private Label whichPlayerTurn;
    @FXML private Label player1PointsLabel;
    @FXML private Label player2PointsLabel;
    @FXML private Button topLeftSquare;
    @FXML private Button topMiddleSquare;
    @FXML private Button topRightSquare;
    @FXML private Button middleLeftSquare;
    @FXML private Button middleMiddleSquare;
    @FXML private Button middleRightSquare;
    @FXML private Button bottomLeftSquare;
    @FXML private Button bottomMiddleSquare;
    @FXML private Button bottomRightSquare;
    private NetworkingClient networkingClient;
    private String sessionId;
    private boolean isNetworked = false;
    private String localPlayerId;
    private String localUsername;
    private String opponentPlayerId;
    private boolean boardLocked = false;
    private int disabledTiles = 0;
    private String opponentUsername;

    @FXML
    public void initialize(){
        background.setStyle("-fx-background-color: #0a0a0a;");
        whichPlayerTurn.setVisible(true);
        PlatformCore core = MainApp.getPlatformCore();
        networkingClient = core.getNetworkingClient("TicTacToe");
        isNetworked = networkingClient != null && networkingClient.isConnected();
        sessionId = core.getMatchmakingLastRoomId("TicTacToe");
        if (isNetworked) {
            Player[] sessionPlayers = core.getSessionPlayers(sessionId);
            if (sessionPlayers != null && sessionPlayers.length == 2) {
                player1 = sessionPlayers[0];
                player2 = sessionPlayers[1];
            } else {
                player1 = new Player("player1");
                player2 = new Player("player2");
            }
            String myId = networkingClient.getClientId();
            String p1Id = player1.getPlayerId();
            String p2Id = player2.getPlayerId();
            if (myId.equals(p1Id)) {
                localPlayerId = p1Id;
                localUsername = player1.getUsername();
                opponentPlayerId = p2Id;
                opponentUsername = player2.getUsername();
            } else if (myId.equals(p2Id)) {
                localPlayerId = p2Id;
                localUsername = player2.getUsername();
                opponentPlayerId = p1Id;
                opponentUsername = player1.getUsername();
            } else {
                // Fallback: assign to player1
                localPlayerId = p1Id;
                localUsername = player1.getUsername();
                opponentPlayerId = p2Id;
                opponentUsername = player2.getUsername();
            }
        } else {
            player1 = new Player("player1");
            player2 = new Player("player2");
            localPlayerId = player1.getPlayerId();
            localUsername = "Player 1";
            opponentPlayerId = player2.getPlayerId();
            opponentUsername = "Player 2";
        }
        engine = new TTTGameEngine();
        gameState = (TTTGameState) engine.createInitialState(new Player[]{player1, player2});
        buttonMoveMap = new HashMap<>();
        buttonMoveMap.put(topLeftSquare, "0, 0");
        buttonMoveMap.put(topMiddleSquare, "0, 1");
        buttonMoveMap.put(topRightSquare, "0, 2");
        buttonMoveMap.put(middleLeftSquare, "1, 0");
        buttonMoveMap.put(middleMiddleSquare, "1, 1");
        buttonMoveMap.put(middleRightSquare, "1, 2");
        buttonMoveMap.put(bottomLeftSquare, "2, 0");
        buttonMoveMap.put(bottomMiddleSquare, "2, 1");
        buttonMoveMap.put(bottomRightSquare, "2, 2");
        Buttons = new Button[]{topLeftSquare, topMiddleSquare, topRightSquare,
                middleLeftSquare, middleMiddleSquare, middleRightSquare,
                bottomLeftSquare, bottomMiddleSquare, bottomRightSquare};
        boardLocked = false;
        updatePlayerTurnLabel();
        player1PointsLabel.setVisible(false);
        player2PointsLabel.setVisible(false);
        if (isNetworked) {
            networkingClient.setNetworkEventListener(new NetworkingClient.NetworkEventListener() {
                @Override
                public void onGameStart(String roomId, String gameType) {
                    // Always set turn to player1 at game start
                    Platform.runLater(() -> {
                        if (player1 != null) {
                            gameState.setCurrentTurnId(player1.getPlayerId());
                            updateTileEnabling();
                        }
                    });
                }
                @Override
                public void onMoveReceived(String moveData) {
                    Platform.runLater(() -> applyNetworkMove(moveData));
                }
            });
        }
        updateTileEnabling();
    }

    private void updatePlayerTurnLabel() {
        String turnId = gameState.getCurrentTurnId();
        if (turnId.equals(localPlayerId)) {
            whichPlayerTurn.setText(localUsername + "'s Turn");
        } else {
            whichPlayerTurn.setText(opponentUsername + "'s Turn");
        }
    }

    private void updateTileEnabling() {
        String turnId = gameState.getCurrentTurnId();
        boolean myTurn = turnId.equals(localPlayerId);
        for (int i = 0; i < Buttons.length; i++) {
            Button btn = Buttons[i];
            boolean isEmpty = btn.getText() == null || btn.getText().isEmpty();
            btn.setDisable(!myTurn || !isEmpty || boardLocked);
        }
    }

    public void placeXO(MouseEvent mouseEvent){
        if (boardLocked) {
            return;
        }
        Button button = (Button) mouseEvent.getSource();
        String move = buttonMoveMap.get(button);
        if (isNetworked) {
            if (!gameState.getCurrentTurnId().equals(localPlayerId)) {
                return;
            }
            networkingClient.submitMove(localPlayerId, move, 0);
        } else {
            engine.applyMove(move, gameState);
            button.setText("x");
            button.setDisable(true);
            disabledTiles++;
            EvaluateGameState();
        }
        updateTileEnabling();
    }

    private void applyNetworkMove(String move) {
        for (Map.Entry<Button, String> entry : buttonMoveMap.entrySet()) {
            if (entry.getValue().equals(move)) {
                Button btn = entry.getKey();
                if (!btn.isDisabled()) {
                    String mark;
                    if (gameState.getCurrentTurnId().equals(player1.getPlayerId())) {
                        mark = "x";
                    } else {
                        mark = "o";
                    }
                    btn.setText(mark);
                    btn.setDisable(true);
                    disabledTiles++;
                    engine.applyMove(move, gameState);
                    EvaluateGameState();
                    updatePlayerTurnLabel();
                    updateTileEnabling();
                }
                break;
            }
        }
        updateTileEnabling();
    }

    public void EvaluateGameState() {
        boolean gameOver = engine.evaluateEnd(gameState) || disabledTiles >= 9;
        if (gameOver) {
            boardLocked = true;
            String winnerId = gameState.getWinnerId();
            String winnerName = null;
            if (winnerId == null) {
                winnerName = "tie";
            } else if (winnerId.equals(player1.getPlayerId())) {
                winnerName = player1.getUsername();
            } else if (winnerId.equals(player2.getPlayerId())) {
                winnerName = player2.getUsername();
            }
            final String finalWinnerName = winnerName;
            // Robustly get the main stage
            Stage mainStage = null;
            try {
                if (background != null && background.getScene() != null && background.getScene().getWindow() instanceof Stage s) {
                    mainStage = s;
                } else {
                    // Try any button's scene
                    for (Button btn : Buttons) {
                        if (btn != null && btn.getScene() != null && btn.getScene().getWindow() instanceof Stage s2) {
                            mainStage = s2;
                            break;
                        }
                    }
                    if (mainStage == null) {
                        mainStage = getCurrentStage();
                    }
                }
            } catch (Exception ex) {
                System.err.println("Error acquiring main stage: " + ex.getMessage());
                mainStage = null;
            }
            if (mainStage == null) {
                System.err.println("Main stage is null, cannot show win/lose popup or return to lobby.");
                return;
            }
            final Stage mainStageFinal = mainStage;
            PauseTransition delay = new PauseTransition(Duration.millis(500));
            delay.setOnFinished(e -> displayWinLoseTiePopup(finalWinnerName, mainStageFinal));
            delay.play();
            if (isNetworked) {
                logMMR(winnerId);
            }
        } else {
            boardLocked = false;
        }
        updateTileEnabling();
    }

    private void logMMR(String winnerId) {
        try {
            int p1mmr = player1.getGlobalMMR();
            int p2mmr = player2.getGlobalMMR();
            if (winnerId == null) {
                player1.recordMatch("TicTacToe", ca.ucalgary.seng300.domain.MatchResult.TIE, p2mmr);
                player2.recordMatch("TicTacToe", ca.ucalgary.seng300.domain.MatchResult.TIE, p1mmr);
            } else if (winnerId.equals(player1.getPlayerId())) {
                player1.recordMatch("TicTacToe", ca.ucalgary.seng300.domain.MatchResult.WIN, p2mmr);
                player2.recordMatch("TicTacToe", ca.ucalgary.seng300.domain.MatchResult.LOSS, p1mmr);
            } else if (winnerId.equals(player2.getPlayerId())) {
                player1.recordMatch("TicTacToe", ca.ucalgary.seng300.domain.MatchResult.LOSS, p2mmr);
                player2.recordMatch("TicTacToe", ca.ucalgary.seng300.domain.MatchResult.WIN, p1mmr);
            }
            ca.ucalgary.seng300.service.PlayerDataStore.updatePlayer(player1);
            ca.ucalgary.seng300.service.PlayerDataStore.updatePlayer(player2);
        } catch (Exception e) {
            System.err.println("Failed to log MMR: " + e.getMessage());
        }
    }

    public void displayWinLoseTiePopup(String winnerName, Stage mainStage){
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);
        AnchorPane root = new AnchorPane();
        root.setPrefSize(900, 700);
        root.setStyle("-fx-background-color: #0a0a0a;");
        String displayText;
        String displayColour;
        if (winnerName.equals(localUsername)){
            displayText = "You win!";
            displayColour = "#28c840";
        } else if (winnerName.equals("tie")){
            displayText = "You tied!";
            displayColour = "#a78bfa";
        } else {
            displayText = winnerName + " wins!";
            displayColour = "#a78bfa";
        }
        Label title = new Label(displayText);
        title.setLayoutX(0);
        title.setLayoutY(200);
        title.setPrefWidth(900);
        title.setAlignment(Pos.CENTER);
        title.setTextFill(Color.web(displayColour));
        title.setFont(Font.font("Silom", 70));
        Button returnToLobbyBtn = new Button("Return to lobby");
        returnToLobbyBtn.setLayoutX(350);
        returnToLobbyBtn.setLayoutY(450);
        returnToLobbyBtn.setPrefSize(200, 60);
        returnToLobbyBtn.setStyle("-fx-background-color: #a78bfa;" +"-fx-text-fill: white;" +"-fx-font-size: 18px;");
        returnToLobbyBtn.setOnAction(e-> {
            popup.close();
            try {
                if (mainStage == null) {
                    System.err.println("Main stage is null, cannot set properties or switch scene. Skipping stage property calls.");
                    return;
                }
                FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
                        "Resource not found: /ca.ucalgary.seng300/Lobby.fxml")
                );
                Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
                scene.setFill(Color.web("#0a0a0a"));
                mainStage.setTitle("Lobby");
                mainStage.setScene(scene);
                mainStage.setMinWidth(1280);
                mainStage.setMinHeight(800);
                mainStage.setResizable(true);
                mainStage.show();
            } catch (IOException ex) {
                System.err.println("Failed to quit game: " + ex.getMessage());
            }
        });
        root.getChildren().addAll(title, returnToLobbyBtn);
        Scene scene = new Scene(root);
        popup.setScene(scene);
        popup.show();
    }

    public void switchToMainScreen(javafx.event.ActionEvent event) {
        try {
            Stage stage = null;
            if (event.getSource() instanceof javafx.scene.Node node && node.getScene() != null) {
                stage = (Stage) node.getScene().getWindow();
            }
            if (stage == null) {
                for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
                    if (w instanceof Stage s && s.isShowing()) {
                        stage = s;
                        break;
                    }
                }
            }
            if (stage == null) {
                System.err.println("Stage is null, cannot set properties or switch scene. Skipping stage property calls.");
                return;
            }
            FXMLLoader fxmlLoader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml"),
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
        } catch (IOException ex) {
            System.err.println("Failed to switch to main screen: " + ex.getMessage());
        }
    }
}
