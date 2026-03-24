package ca.ucalgary.seng300.domain;

/**
 * Represents player ranking tiers in the game platform.
 * Ranks progress from Bronze to Grandmaster (lowest to highest).
 */
public enum Rank {
    BRONZE,
    SILVER,
    GOLD,
    PLATINUM,
    DIAMOND,
    MASTER,
    GRANDMASTER;

    /**
     * Gets the next higher rank.
     * Returns the same rank if already at the highest.
     *
     * @return  The next rank in progression
     */
    public Rank getNextRank() {
        // TODO: Implement rank progression logic
        return this;
    }

    /**
     * Gets the previous lower rank.
     * Returns the same rank if already at the lowest.
     *
     * @return The previous rank in progression
     */
    public Rank getPreviousRank() {
        // TODO: Implement rank demotion logic
        return this;
    }

    /**
     * Gets the minimum MMR threshold for this rank.
     *
     * @return The MMR threshold value
     */
    public int getMMRThreshold() {
        // TODO: Implement MMR threshold lookup
        return 0;
    }
}
