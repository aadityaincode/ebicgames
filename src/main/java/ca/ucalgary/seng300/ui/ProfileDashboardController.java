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
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Displays user statistics and match history
 */
public class ProfileDashboardController {

    @FXML private Label usernameLabel;
    @FXML private Label rankLabel;
    @FXML private Label winsLabel;
    @FXML private Label lossesLabel;
    @FXML private Label tiesLabel;
    @FXML private Label totalGamesLabel;
    @FXML private Label winRateLabel;
    @FXML private TextFlow gamesBreakdownLabel;
    @FXML private ListView<String> matchHistoryList;

    private Player currentPlayer;

    private static String selectedUsername = null;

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
            // Use the correct username if set correctly, otherwise show the logged in player's username
            String usernameToLoad = (selectedUsername != null) ? selectedUsername : currentPlayer.getUsername();

            // Clear after use
            selectedUsername = null;

            // Reload player from database to get latest stats
            currentPlayer = PlayerDataStore.findPlayerByUsername(usernameToLoad);

            Map<String, GameStats> playerGameStats = currentPlayer.getAllStats();

            // Use correct game type keys from database (TicTacToe, RPS, Connect4)
            GameStats tttStats = playerGameStats.getOrDefault("TicTacToe", new GameStats("TicTacToe"));
            GameStats rpsStats = playerGameStats.getOrDefault("RPS", new GameStats("RPS"));
            GameStats c4Stats  = playerGameStats.getOrDefault("Connect4",  new GameStats("Connect4"));

            int totalWins   = tttStats.getWins()   + c4Stats.getWins()   + rpsStats.getWins();
            int totalLosses = tttStats.getLosses() + c4Stats.getLosses() + rpsStats.getLosses();
            int totalTies =  tttStats.getTies() + c4Stats.getTies() +  rpsStats.getTies();
            int totalGames = totalWins + totalLosses + totalTies;
            int mmr = currentPlayer.getGlobalMMR();
            
            // Calculate rank from MMR
            String rank = calculaterRank(mmr);

            displayStats(currentPlayer.getUsername(), rank, totalWins, totalLosses, totalTies, totalGames, mmr, tttStats, rpsStats, c4Stats);

        } catch (IOException e) {
            System.err.println("Failed to load player stats: " + e.getMessage());
        }
    }

    /**
     * Calculate rank based on MMR - synced with Player.updateRank() logic
     */
    private String calculaterRank(int mmr) {
        if (mmr >= 2300) return "Grandmaster";
        if (mmr >= 1800) return "Master";
        if (mmr >= 1400) return "Diamond";
        if (mmr >= 1000) return "Platinum";
        if (mmr >= 600) return "Gold";
        if (mmr >= 300) return "Silver";
        return "Bronze";
    }

    /**
     * Generate match history from game statistics
     * Creates a synthetic but realistic list of recent matches based on win/loss/tie counts
     */
    private String[] generateMatchHistory(Map<String, GameStats> statsMap) {
        java.util.List<String> matches = new java.util.ArrayList<>();

        // Map game type keys to display names
        java.util.Map<String, String> gameTypeNames = new java.util.HashMap<>();
        gameTypeNames.put("TicTacToe", "TicTacToe");
        gameTypeNames.put("RPS", "RockPaperScissors");
        gameTypeNames.put("Connect4", "ConnectFour");

        // Add matches for each game type (show latest wins/losses)
        for (String gameType : new String[]{"TicTacToe", "RPS", "Connect4"}) {
            GameStats stats = statsMap.get(gameType);
            if (stats != null && stats.getGamesPlayed() > 0) {
                String gameName = gameTypeNames.get(gameType);
                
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
    private void displayStats(String username, String rank, int wins, int losses, int ties, int totalGames, int mmr, GameStats tttStats, GameStats rpsStats, GameStats c4Stats) {
        usernameLabel.setText("Username: " + username);
        rankLabel.setText("Rank: " + rank);
        winsLabel.setText(String.valueOf(wins));
        lossesLabel.setText(String.valueOf(losses));
        tiesLabel.setText(String.valueOf(ties));
        totalGamesLabel.setText(String.valueOf(totalGames));

        // Calculate and display win rate
        double winRate = (totalGames == 0) ? 0.0 : (double) wins / totalGames * 100;
        winRateLabel.setText(String.format("%.1f%%", winRate));

        // Build games breakdown with styled text - game names white, numbers green
        java.util.List<String> gameCounts = new java.util.ArrayList<>();
        
        if (tttStats.getGamesPlayed() > 0) {
            gameCounts.add("TicTacToe|" + tttStats.getGamesPlayed());
        }
        if (rpsStats.getGamesPlayed() > 0) {
            gameCounts.add("RPS|" + rpsStats.getGamesPlayed());
        }
        if (c4Stats.getGamesPlayed() > 0) {
            gameCounts.add("Connect4|" + c4Stats.getGamesPlayed());
        }
        
        // Clear and populate TextFlow
        gamesBreakdownLabel.getChildren().clear();
        if (gameCounts.isEmpty()) {
            Text noGames = new Text("No games played");
            noGames.setFill(Color.web("#ffffff"));
            gamesBreakdownLabel.getChildren().add(noGames);
        } else {
            for (int i = 0; i < gameCounts.size(); i++) {
                String entry = gameCounts.get(i);
                String[] parts = entry.split("\\|");
                String gameName = parts[0];
                String gameCount = parts[1];
                
                // White text for game name
                Text nameText = new Text(gameName + ": ");
                nameText.setFill(Color.web("#ffffff"));
                gamesBreakdownLabel.getChildren().add(nameText);
                
                // Green text for number
                Text countText = new Text(gameCount);
                countText.setFill(Color.web("#d3ffde"));
                gamesBreakdownLabel.getChildren().add(countText);
                
                // Add spacing between entries
                if (i < gameCounts.size() - 1) {
                    Text spacing = new Text("   ");
                    spacing.setFill(Color.web("#ffffff"));
                    gamesBreakdownLabel.getChildren().add(spacing);
                }
            }
        }

        // Display match history
        String[] recentMatches = generateMatchHistory(new java.util.HashMap<String, GameStats>() {{
            put("TicTacToe", tttStats);
            put("RPS", rpsStats);
            put("Connect4", c4Stats);
        }});
        
        ObservableList<String> matchList = FXCollections.observableArrayList(recentMatches);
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

    public static void setUsername(String username) {
        selectedUsername = username;
    }

}
