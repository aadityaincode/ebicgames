package ca.ucalgary.seng300.game.state;

/**
 * Game state object for connect four
 * @author Quinn Schulz (quinn.schulz@ucalgary.ca)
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

    public CFourGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.board = new int[6][7];
        this.currentTurnId = player1Id;
    }

    public int[][] getBoard() {
        return board;
    }

    public String getCurrentTurnId() {
        return currentTurnId;
    }

    public void setCurrentTurnId(String currentTurnId) {
        this.currentTurnId = currentTurnId;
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
}
