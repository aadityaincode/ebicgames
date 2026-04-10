package ca.ucalgary.seng300.game.state;

/**
 * Game state object for connect four
 * @version 1.1
 */

public class CFourGameState {
    private final String player1Id;
    private final String player2Id;
    private final int[][] board;
    private String currentTurnId;
    private String winnerId;
    private static final int ROWS = 6;
    private static final int COLS = 7;

    /**
     * Constructor method for current game state
     * @param player1Id the first player ID
     * @param player2Id the second player ID
     */
    public CFourGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.board = new int[6][7];
        this.currentTurnId = player1Id;
    }

    /**
     * Method for determining who won the game
     * @return the player ID of who won the game, otherwise null
     */
    public String checkWinner() {
        int filledCells = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int piece = board[row][col];
                if (piece == 0) { continue; } else { filledCells += 1; }

                // Check horizontal win
                if (col + 3 < COLS && piece == board[row][col + 1] && piece == board[row][col + 2] && piece == board[row][col + 3]) {
                    return piece == 1 ? getPlayer1Id() : getPlayer2Id();
                }
                // Check vertical win
                if (row + 3 < ROWS && piece == board[row + 1][col] && piece == board[row + 2][col] && piece == board[row + 3][col]) {
                    return piece == 1 ? getPlayer1Id() : getPlayer2Id();
                }
                // Check diagonal down right win
                if (row + 3 < ROWS && col + 3 < COLS && piece == board[row + 1][col + 1] && piece == board[row + 2][col + 2] && piece == board[row + 3][col + 3]) {
                    return piece == 1 ? getPlayer1Id() : getPlayer2Id();
                }
                // Check diagonal down left win
                if (row + 3 < ROWS && col - 3 >= 0 && piece == board[row + 1][col - 1] && piece == board[row + 2][col - 2] && piece == board[row + 3][col - 3]) {
                    return piece == 1 ? getPlayer1Id() : getPlayer2Id();
                }
                // Board has filled up: tie condition
                if (filledCells >= ROWS * COLS) {
                    return "TIE";
                }
            }
        }
        return null;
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
     * Retrieve the current board
     * @return the current board state
     */
    public int[][] getBoard() {
        return board;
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
}
