package ca.ucalgary.seng300.game.state;

/**
 * Game state object for rock paper scissors
 * @version 1.1
 */

public class RPSGameState {
    private final String player1Id;
    private final String player2Id;
    private String player1Move;
    private String player2Move;
    private int[] playerWins;
    private String currentTurnId;
    private String winnerId;

    /**
     * Constructor method for current game state
     * @param player1Id the first player ID
     * @param player2Id the second player ID
     */
    public RPSGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.playerWins = new int[2];
        this.currentTurnId = player1Id;
    }

    /**
     * Method for determining who won the game
     * @return the player ID of who won the game, otherwise null
     */
    public void checkWinner() {
        switch (player1Move) {
            case "Rock":
                if (player2Move.equals("Scissors")) {
                    playerWins[0]++;
                }
                else if (player2Move.equals("Paper")) {
                    playerWins[1]++;
                }
                return;
            case "Paper":
                if (player2Move.equals("Rock")) {
                    playerWins[0]++;
                }
                else if (player2Move.equals("Scissors")) {
                    playerWins[1]++;
                }
                return;
            case "Scissors":
                if (player2Move.equals("Paper")) {
                    playerWins[0]++;
                }
                else if (player2Move.equals("Rock")) {
                    playerWins[1]++;
                }
        }
    }



    /**
     * Setter method for current turn
     * @param currentTurnId the ID to be set
     */
    public void setCurrentTurnId(String currentTurnId) {
        this.currentTurnId = currentTurnId;
    }

    /**
     * Setter method for winner ID
     * @param winnerId the ID to be set
     */
    public void setWinnerId(String winnerId) {
        this.winnerId = winnerId;
    }

    /**
     * Setter method for current wins
     * @param wins the 2D array of wins to be set
     */
    public void setWins(int[] wins) {
        playerWins = wins;
    }

    /**
     * Setter method for player 1 move
     * @param move the move to be played
     */
    public void setPlayer1Move(String move) {
        this.player1Move = move;
    }

    /**
     * Setter method for player 2 move
     * @param move the move to be played
     */
    public void setPlayer2Move(String move) {
        this.player2Move = move;
    }

    /**
     * Retrieve the current turn ID
     * @return the current turn ID
     */
    public String getCurrentTurnId() {
        return currentTurnId;
    }

    /**
     * Retrieve the winner ID
     * @return the winner ID
     */
    public String getWinnerId() {
        return winnerId;
    }

    /**
     * Retrieve the current win count
     * @return the current win count
     */
    public int[] getWins() {
        return playerWins;
    }

    /**
     * Retrieve player 1's ID
     * @return player 1's ID
     */
    public String getPlayer1Id() {
        return player1Id;
    }

    /**
     * Retrieve player 2's ID
     * @return player 2's ID
     */
    public String getPlayer2Id() {
        return player2Id;
    }

    /**
     * Retrieve player 1's move
     * @return player 1's move
     */
    public String getPlayer1Move() {
        return player1Move;
    }

    /**
     * Retrieve player 2's move
     * @return player 2's move
     */
    public String getPlayer2Move() {
        return player2Move;
    }
}
