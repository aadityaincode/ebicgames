package ca.ucalgary.seng300.game.state;

/**
 * Game state object for rock paper scissors
 * @author Danny Nguyen (danny.nguyen2@ucalgary.ca)
 * @version 1.0
 */

public class RPSGameState {
    private final String player1Id;
    private final String player2Id;
    private String player1Move;
    private String player2Move;
    private int[] playerWins;
    private String currentTurnId;
    private String winnerId;

    public RPSGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.playerWins = new int[2];
        this.currentTurnId = player1Id;
    }

    public String getPlayer1Id() {
        return player1Id;
    }

    public String getPlayer2Id() {
        return player2Id;
    }

    public String getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(String winnerId) {
        this.winnerId = winnerId;
    }

    public String getCurrentTurnId() {
        return currentTurnId;
    }

    public void setCurrentTurnId(String currentTurnId) {
        this.currentTurnId = currentTurnId;
    }

    public String getPlayer1Move() {
        return player1Move;
    }

    public void setPlayer1Move(String move) {
        this.player1Move = move;
    }

    public String getPlayer2Move() {
        return player2Move;
    }

    public void setPlayer2Move(String move) {
        this.player2Move = move;
    }

    public int[] getWins() {
        return playerWins;
    }

    // "playerWins" is meant to be used as a tuple, so [2, 1] would be 2 wins for p1 and 1 win for p2 for example
    public void setWins(int[] wins) {
        playerWins = wins;
    }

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
}
