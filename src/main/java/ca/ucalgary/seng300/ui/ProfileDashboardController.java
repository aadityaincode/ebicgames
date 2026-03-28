package ca.ucalgary.seng300.ui;

import ca.ucalgary.seng300.domain.GameStats;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.IOException;

import java.io.IOException;
import java.util.Map;

/**
 * Displays user statistics and match history
 */
public class ProfileDashboardController {

    @FXML private Label usernameLabel;
    @FXML private Label winsLabel;
    @FXML private Label lossesLabel;
    @FXML private Label ratingLabel;
    @FXML private Label winRateLabel;
    @FXML private ListView<String> matchHistoryList;

    private String username;


    /**
     * Initialize the controller
     * Called automatically when FXML is loaded
     */
    @FXML
    public void initialize() {
        this.username = "user123";
        loadUserStats();
    }

    /**
     * Load user statistics
     * TODO: Replace with Platform Core API call
     */
    private void loadUserStats(){
        try {
            Player player = PlayerDataStore.findPlayerByUsername(username);

            if (player == null) {
                System.out.println("Player " + username + " not found");
                return;
            }

            Map<String, GameStats> playerGameStats = player.getAllStats();

            // Safely get stats — default to 0 if player hasn't played that game
            GameStats tttStats = playerGameStats.getOrDefault("ttt", new GameStats("ttt"));
            GameStats rpsStats = playerGameStats.getOrDefault("rps", new GameStats("rps"));
            GameStats cfourStats  = playerGameStats.getOrDefault("cfour",  new GameStats("cfour"));

            int totalWins   = tttStats.getWins()   + cfourStats.getWins()   + rpsStats.getWins();
            int totalLosses = tttStats.getLosses() + cfourStats.getLosses() + rpsStats.getLosses();
            int totalTies =  tttStats.getTies() + cfourStats.getTies() +  rpsStats.getTies();
            int rating      = player.getGlobalMMR();

            String[] recentMatches = {
                    "✓ Win vs Player2 (TicTacToe)",
                    "✗ Loss vs Player5 (ConnectFour)",
                    "✓ Win vs Player3 (TicTacToe)",
                    "✓ Win vs Player7 (ConnectFour)",
                    "✗ Loss vs Player1 (TicTacToe)",
                    "✓ Win vs Player9 (ConnectFour)"
            };

            displayStats(player.getUsername(), totalWins, totalLosses,totalTies, rating, recentMatches);

        } catch (IOException e) {
            System.err.println("Failed to load player stats: " + e.getMessage());
        }
    }




    /**
     * Display stats in the UI
     */
    private void displayStats(String username, int wins, int losses, int ties, int rating, String[] matches) {
        usernameLabel.setText("Username: " + username);
        winsLabel.setText(String.valueOf(wins));
        lossesLabel.setText(String.valueOf(losses));
        ratingLabel.setText(String.valueOf(rating));

        // Calculate and display win rate
        int totalGames = wins + losses;
        double winRate = (totalGames == 0) ? 0.0 : (double) wins / totalGames * 100;
        winRateLabel.setText(String.format("%.1f%%", winRate));

        // Display match history
        ObservableList<String> matchList = FXCollections.observableArrayList(matches);
        matchHistoryList.setItems(matchList);
    }




    

    /**
     * Handle Refresh button click
     */
    @FXML
    private void handleRefreshButton() throws IOException {
        System.out.println("Refresh button clicked");
        Player player = PlayerDataStore.findPlayerByUsername(username);
        int playerId = player.getPlayerId();
        loadUserStats();
    }

        /**
    * Handle Return to Lobby button click
    * Navigates back to the main game lobby/dashboard
    */
    @FXML
    private void handleReturnToLobby() {
        try {
            // Load the lobby FXML
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ca.ucalgary.seng300/fxml/Lobby.fxml")
            );
            Parent root = loader.load();
            
            // Get current stage and switch scene
            Stage stage = (Stage) usernameLabel.getScene().getWindow();
            Scene scene = new Scene(root, 1280, 720);
            stage.setScene(scene);
            stage.show();
            
            System.out.println("Successfully returned to lobby");
            
        } catch (IOException e) {
            System.err.println("Failed to load lobby FXML: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Set the user ID (called when navigating from other screens)
     */
    public void setUserId(String username,  String filePath) throws IOException {
        this.username = username;
        loadUserStats();
    }
}

