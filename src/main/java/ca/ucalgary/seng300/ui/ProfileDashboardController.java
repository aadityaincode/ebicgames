package ca.ucalgary.seng300.ui;

import java.io.IOException;
import java.util.Map;

import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.domain.GameStats;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

/**
 * Displays user statistics and match history
 */
public class ProfileDashboardController {

    @FXML private Label usernameLabel;
    @FXML private Label winsLabel;
    @FXML private Label lossesLabel;
    @FXML private Label tiesLabel;
    @FXML private Label ratingLabel;
    @FXML private Label winRateLabel;
    @FXML private ListView<String> matchHistoryList;

    private Player currentPlayer;


    /**
     * Initialize the controller
     * Called automatically when FXML is loaded
     */
    @FXML
    public void initialize() {
        this.currentPlayer = MainApp.getCurrentPlayer();
        loadUserStats();
    }

    /**
     * Load user statistics from current logged-in player
     * Uses MainApp.getCurrentPlayer() as the single source of truth
     */
    private void loadUserStats(){
        try {
            // Reload player from database to get latest stats
            currentPlayer = PlayerDataStore.findPlayerByUsername(currentPlayer.getUsername());

            Map<String, GameStats> playerGameStats = currentPlayer.getAllStats();

            // Safely get stats — default to 0 if player hasn't played that game
            GameStats tttStats = playerGameStats.getOrDefault("ttt", new GameStats("ttt"));
            GameStats rpsStats = playerGameStats.getOrDefault("rps", new GameStats("rps"));
            GameStats c4Stats  = playerGameStats.getOrDefault("c4",  new GameStats("c4"));

            int totalWins   = tttStats.getWins()   + c4Stats.getWins()   + rpsStats.getWins();
            int totalLosses = tttStats.getLosses() + c4Stats.getLosses() + rpsStats.getLosses();
            int totalTies =  tttStats.getTies() + c4Stats.getTies() +  rpsStats.getTies();
            int rating      = currentPlayer.getGlobalMMR();

            // Generate match history from actual game stats instead of hardcoded
            String[] recentMatches = generateMatchHistory(playerGameStats);

            displayStats(currentPlayer.getUsername(), totalWins, totalLosses, totalTies, rating, recentMatches);

        } catch (IOException e) {
            System.err.println("Failed to load player stats: " + e.getMessage());
        }
    }

    /**
     * Generate match history from game statistics
     * Creates a synthetic but realistic list of recent matches based on win/loss/tie counts
     */
    private String[] generateMatchHistory(Map<String, GameStats> statsMap) {
        java.util.List<String> matches = new java.util.ArrayList<>();

        // Map game type codes to display names
        java.util.Map<String, String> gameTypeNames = new java.util.HashMap<>();
        gameTypeNames.put("ttt", "TicTacToe");
        gameTypeNames.put("rps", "RockPaperScissors");
        gameTypeNames.put("c4", "ConnectFour");

        // Add matches for each game type (show latest wins/losses)
        for (String gameCode : new String[]{"ttt", "rps", "c4"}) {
            GameStats stats = statsMap.get(gameCode);
            if (stats != null && stats.getGamesPlayed() > 0) {
                String gameName = gameTypeNames.get(gameCode);
                
                // Add recent wins
                int winsToShow = Math.min(stats.getWins(), 3); // Show up to 3 wins
                for (int i = 0; i < winsToShow; i++) {
                    matches.add("✓ Win (" + gameName + ")");
                }
                
                // Add recent losses
                int lossesToShow = Math.min(stats.getLosses(), 2); // Show up to 2 losses
                for (int i = 0; i < lossesToShow; i++) {
                    matches.add("✗ Loss (" + gameName + ")");
                }
                
                // Add ties
                int tiesToShow = Math.min(stats.getTies(), 1); // Show up to 1 tie
                for (int i = 0; i < tiesToShow; i++) {
                    matches.add("~ Tie (" + gameName + ")");
                }
            }
        }

        // If no matches, show placeholder
        if (matches.isEmpty()) {
            matches.add("No matches played yet");
        }

        return matches.toArray(new String[0]);
    }

    /**
     * Display stats in the UI
     */
    private void displayStats(String username, int wins, int losses, int ties, int rating, String[] matches) {
        usernameLabel.setText("Username: " + username);
        winsLabel.setText(String.valueOf(wins));
        lossesLabel.setText(String.valueOf(losses));
        tiesLabel.setText(String.valueOf(ties));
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
     * Reloads player stats from database and updates UI
     */
    @FXML
    private void handleRefreshButton() {
        System.out.println("Refresh button clicked");
        loadUserStats();
        System.out.println("Stats refreshed successfully");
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
            Scene scene = new Scene(root, 1280, 800);
            stage.setWidth(1280);
            stage.setHeight(800);
            stage.setMinWidth(1280);
            stage.setMinHeight(800);
            stage.setResizable(true);
            stage.setScene(scene);
            stage.show();
            
            System.out.println("Successfully returned to lobby");
            
        } catch (IOException e) {
            System.err.println("Failed to load lobby FXML: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
