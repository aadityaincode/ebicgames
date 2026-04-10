package ca.ucalgary.seng300.domain;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a player in the multiplayer game platform
 * Manages player identity, global ranking, and per-game statistics
 * @version 1.2
 */

public class Player {
    private int playerId;
    private String username;
    private String password;
    private Rank globalRank;
    private Integer globalMMR;
    private Map<String, GameStats> statsByGame;
    private Boolean status;
    private static final int MMR_K_Factor = 30;
    private static final int startingMMR = 0;

    /**
     * Creates a new player with the given unique ID
     * Initializes with default value of Bronze rank, 0 MMR and empty stats
     * @param playerId Unique identifier for the player
     */
    public Player(int playerId) {
        this.playerId = playerId;
        this.username = "";
        this.password = "";
        this.globalRank = Rank.BRONZE;
        this.globalMMR = startingMMR;
        this.statsByGame = new HashMap<>();
        this.status = false;
    }

    /**
     * Updates the player's username
     * @param newUsername The new username to set
     */
    public void updateUsername(String newUsername) {
        this.username = newUsername;
    }

    /**
     * Updates the player's password
     * @param newPassword The new password to set
     */
    public void updatePassword(String newPassword) {
        this.password = newPassword;
    }

    /**
     * Updates the player's MMR by the specified number
     * @param opponentMMR Matchmaking rating of opponent
     * @param actualScore outcome of the match (1 if player wins, 0.5 if drawn, 0 if loss)
     */
    private void updateMMR(double opponentMMR, double actualScore) {
        double expected = expectedScore(opponentMMR);
        globalMMR += (int) (MMR_K_Factor * (actualScore - expected));
        if (globalMMR < 0){
            globalMMR = 0;
        }
    }

    /**
     * Updates the player's rank based on current MMR by using predefined thresholds in the Rank enum
     * Conditional branches represent levels of ranks
     */
    private void updateRank() {
        if (globalMMR >= 2300) {
            globalRank = Rank.GRANDMASTER;
        } else if (globalMMR >= 1800) {
            globalRank = Rank.MASTER;
        } else if (globalMMR >= 1400) {
            globalRank = Rank.DIAMOND;
        } else if (globalMMR >= 1000) {
            globalRank = Rank.PLATINUM;
        } else if (globalMMR >= 600) {
            globalRank = Rank.GOLD;
        } else if (globalMMR >= 300) {
            globalRank = Rank.SILVER;
        } else {
            globalRank = Rank.BRONZE;
        }
    }

    /**
     * Records the result of a match and updates both game-specific stats and global MMR
     * @param gameType The type of game played
     * @param result The match result (WIN, LOSS, or TIE)
     */
    public void recordMatch(String gameType, MatchResult result, int opponentMMR) {
        GameStats stats = getStatsForGame(gameType);
        double actualScore;

        // Check possible win conditions
        switch (result) {
            case WIN:
                stats.recordWin();
                actualScore = 1.0;
                break;
            case LOSS:
                stats.recordLoss();
                actualScore = 0.0;
                break;
            case TIE:
                stats.recordTie();
                actualScore = 0.5;
                break;
            default:
                throw new IllegalArgumentException("Invalid match result: " + result);
        }
        updateMMR(opponentMMR, actualScore);
        updateRank();
    }

    /**
     * Calculates the Elo expected score (winning probability) for this player against an opponent.
     * @param opponentMMR the opponent's MMR
     * @return expected probability (0 - 1) that player beats opponent
     */
    private double expectedScore(double opponentMMR){
        return 1.0 / (1.0 + Math.pow(10.0, (opponentMMR - this.globalMMR) / 400.0));
    }



    /**
     * Update the statsByGame attribute
     * @param gameType the current game type
     * @param gameStats new GameStats object
     */
    public void setGameStats(String gameType, GameStats gameStats) {
        statsByGame.put(gameType, gameStats);
    }

    /**
     * Update global MMR
     * @param globalMMR new integer attribute
     */
    public void setGlobalMMR(int globalMMR) {
        this.globalMMR = globalMMR;
    }

    /**
     * Update global rank
     * @param globalRank new Rank attribute
     */
    public void setGlobalRank(Rank globalRank) {
        this.globalRank = globalRank;
        updateRank();
    }

    /**
     * Update status
     * @param status new boolean attribute
     */
    public void setStatus(Boolean status) {
        this.status = status;
    }



    /**
     * Retrieves statistics for a specific game type
     * @param gameType the type of game
     * @return GameStats object containing statistics for the specified game
     */
    public GameStats getStatsForGame(String gameType) {
        if (!statsByGame.containsKey(gameType)) {
            statsByGame.put(gameType, new GameStats(gameType));
        }
        return statsByGame.get(gameType);
    }

    /**
     * Retrieves all game states
     * @return the statsByGame attribute
     */
    public Map<String, GameStats> getAllStats() {
        return statsByGame;
    }

    /**
     * Retrieves player ID
     * @return the player ID attribute
     */
    public int getPlayerId() {
        return playerId;
    }

    /**
     * Retrieves player username
     * @return the player username attribute
     */
    public String getUsername() {
        return username;
    }

    /**
     * Retrieves player password
     * @return the player password attribute
     */
    public String getPassword() {
        return password;
    }

    /**
     * Gets the player's current global rank
     * @return the current Rank
     */
    public Rank getGlobalRank() {
        return globalRank;
    }

    /**
     * Gets the player's current global MMR
     * @return the current MMR value
     */
    public int getGlobalMMR() {
        return globalMMR;
    }

    /**
     * Gets the player's current status
     * @return the current status
     */
    public Boolean getStatus() {
        return status;
    }
}