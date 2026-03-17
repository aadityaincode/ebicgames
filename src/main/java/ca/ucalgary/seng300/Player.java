package ca.ucalgary.seng300;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a player in the multiplayer game platform.
 * Manages player identity, global ranking, and per-game statistics.
 */
public class Player {
    private int playerId;
    private String username;
    private String email;
    private String password;
    private Rank globalRank;
    private int globalMMR;
    private Map<String, GameStats> statsByGame;
    private Boolean status;

    /**
     * Creates a new player with the given unique ID.
     * Initializes with default value of Bronze rank, 0 MMR and empty stats.
     *
     * @param playerId Unique identifier for the player
     */
    public Player(int playerId) {
        this.playerId = playerId;
        this.username = "";
        this.email = "";
        this.password = "";
        this.globalRank = Rank.BRONZE;
        this.globalMMR = 0;
        this.statsByGame = new HashMap<>();
    }

    /**
     * Authenticates the player into the system.
     */
    public void login() {
        // Stub: Authentication logic might be implemented later
    }

    /**
     * Logs the player out of the system.
     */
    public void logout() {
        // Stub: Logout logic might be implemented later
    }

    /**
     * Retrieves statistics for a specific game type.
     * Creates new GameStats entry if player hasn't played this game yet.
     *
     * @param gameType The type of game (TicTacToe, RockPaperScissors, Connect4)
     * @return GameStats object containing statistics for the specified game
     */
    public GameStats getStatsForGame(String gameType) {
        if (!statsByGame.containsKey(gameType)) {
            statsByGame.put(gameType, new GameStats(gameType));
        }
        return statsByGame.get(gameType);
    }

    /**
     * Records the result of a match and updates both game-specific stats and global MMR.
     *
     * @param gameType The type of game played
     * @param result The match result (WIN, LOSS, or TIE)
     */
    public void recordMatch(String gameType, MatchResult result) {
        GameStats stats = getStatsForGame(gameType);

        switch (result) {
            case WIN:
                stats.recordWin();
                updateMMR(25); // +25 MMR for a win
                break;
            case LOSS:
                stats.recordLoss();
                updateMMR(-20); // -20 MMR for a loss
                break;
            case TIE:
                stats.recordTie();
                updateMMR(5); // +5 MMR for a tie
                break;
        }

        updateRank();
    }

    /**
     * Updates the player's MMR by the specified number.
     *
     * @param number The amount to change MMR by (positive or negative)
     */
    private void updateMMR(int number) {
        globalMMR += number;
        if (globalMMR < 0) {
            globalMMR = 0;
        }
    }

    /**
     * Updates the player's rank based on current MMR by using predefined thresholds in the Rank enum.
     */
    private void updateRank() {
        if (globalMMR >= 3000) {
            globalRank = Rank.GRANDMASTER;
        } else if (globalMMR >= 2500) {
            globalRank = Rank.MASTER;
        } else if (globalMMR >= 2000) {
            globalRank = Rank.DIAMOND;
        } else if (globalMMR >= 1500) {
            globalRank = Rank.PLATINUM;
        } else if (globalMMR >= 1000) {
            globalRank = Rank.GOLD;
        } else if (globalMMR >= 500) {
            globalRank = Rank.SILVER;
        } else {
            globalRank = Rank.BRONZE;
        }
    }

    /**
     * Gets the player's current global rank.
     *
     * @return The current Rank
     */
    public Rank getGlobalRank() {
        return globalRank;
    }

    /**
     * Gets the player's current global MMR.
     *
     * @return The current MMR value
     */
    public int getGlobalMMR() {
        return globalMMR;
    }

    /**
     * Updates the player's username.
     *
     * @param newUsername The new username to set
     */
    public void updateUsername(String newUsername) {
        this.username = newUsername;
    }

    /**
     * Updates the player's email address.
     *
     * @param newEmail The new email to set
     */
    public void updateEmail(String newEmail) {
        this.email = newEmail;
    }

    /**
     * Updates the player's password.
     *
     * @param newPassword The new password to set
     */
    public void updatePassword(String newPassword) {
        this.password = newPassword;
    }

    // Getters for basic attributes
    public int getPlayerId() {
        return playerId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setGlobalMMR(int globalMMR) {this.globalMMR = globalMMR;}

    public void setGlobalRank(Rank globalRank) {this.globalRank = globalRank;}

    public void setStatus(Boolean status) {this.status = status;}
    public Boolean getStatus() {return status;}
}