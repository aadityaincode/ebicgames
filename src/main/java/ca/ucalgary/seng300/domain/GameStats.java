package ca.ucalgary.seng300.domain;

/**
 * Tracks statistics for a player in a specific game type
 * Maintains wins, losses, ties, and calculates win rate
 * @version 1.1
 */

public class GameStats {
    private String gameType;
    private int gamesPlayed;
    private int wins;
    private int losses;
    private int ties;

    /**
     * Creates a new GameStats instance for the specified game type
     * @param gameType The type of game these stats are for
     */
    public GameStats(String gameType) {
        this.gameType = gameType;
        this.gamesPlayed = 0;
        this.wins = 0;
        this.losses = 0;
        this.ties = 0;
    }

    /**
     * Set game stats with given attributes
     * Updates game stats object that is associated with each player
     */
    public void setGameStats(String gameType, int gamesPlayed, int wins, int losses, int ties) {
        this.gameType = gameType;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.losses = losses;
        this.ties = ties;
    }

    /**
     * Records a win for this game type
     * Increments both wins and total games played
     */
    public void recordWin() {
        wins++;
        gamesPlayed++;
    }

    /**
     * Records a loss for this game type
     * Increments both losses and total games played
     */
    public void recordLoss() {
        losses++;
        gamesPlayed++;
    }

    /**
     * Records a tie for this game type
     * Increments both ties and total games played
     */
    public void recordTie() {
        ties++;
        gamesPlayed++;
    }



    /**
     * Gets the total number of games played
     * @return Total games played
     */
    public int getGamesPlayed() {
        return gamesPlayed;
    }

    /**
     * Gets the number of wins
     * @return Number of wins
     */
    public int getWins() {
        return wins;
    }

    /**
     * Gets the number of losses
     * @return Number of losses
     */
    public int getLosses() {
        return losses;
    }

    /**
     * Gets the number of ties
     * @return Number of ties
     */
    public int getTies() {
        return ties;
    }

    /**
     * Gets the game type these stats are for
     * @return The game type
     */
    public String getGameType() {
        return gameType;
    }
}