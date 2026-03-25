package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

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

    private String userId;

    /**
     * Initialize the controller
     * Called automatically when FXML is loaded
     */
    @FXML
    public void initialize() {
        this.userId = "user123";
        loadUserStats();
    }

    /**
     * Load user statistics
     * TODO: Replace with Platform Core API call
     */
    private void loadUserStats() {
        // Mock data for now
        String username = "Player123";
        int wins = 45;
        int losses = 12;
        int rating = 1850;
        String[] recentMatches = {
                "✓ Win vs Player2 (TicTacToe)",
                "✗ Loss vs Player5 (ConnectFour)",
                "✓ Win vs Player3 (TicTacToe)",
                "✓ Win vs Player7 (ConnectFour)",
                "✗ Loss vs Player1 (TicTacToe)",
                "✓ Win vs Player9 (ConnectFour)"
        };

        displayStats(username, wins, losses, rating, recentMatches);
    }




    /**
     * Display stats in the UI
     */
    private void displayStats(String username, int wins, int losses, int rating, String[] matches) {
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
     * Handle Home button click
     */
    @FXML
    private void handleHomeButton() {
        System.out.println("Home button clicked");
        // TODO: NavigationController.navigateTo(new HomePage());
    }

    /**
     * Handle Profile button click
     */
    @FXML
    private void handleProfileButton() {
        System.out.println("Profile button clicked");
    }

    /**
     * Handle Settings button click
     */
    @FXML
    private void handleSettingsButton() {
        System.out.println("Settings button clicked");
        // TODO: NavigationController.navigateTo(new Settings());
    }

    /**
     * Handle Refresh button click
     */
    @FXML
    private void handleRefreshButton() {
        System.out.println("Refresh button clicked");
        loadUserStats();
    }

    /**
     * Handle Return to Lobby button click
     */
    @FXML
    private void handleReturnToLobby() {
        System.out.println("Return to lobby clicked");
        // TODO: NavigationController.navigateTo(new MainGameDashboard());
    }

    /**
     * Set the user ID (called when navigating from other screens)
     */
    public void setUserId(String userId) {
        this.userId = userId;
        loadUserStats();
    }

}

