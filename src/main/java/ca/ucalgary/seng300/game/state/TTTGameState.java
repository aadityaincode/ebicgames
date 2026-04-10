package ca.ucalgary.seng300.game.state;

/**
 * Game state object for tic tac toe
 * @version 1.1
 */

public class TTTGameState {
    private final String player1Id;
    private final String player2Id;
    private final char[][] board;
    private String currentTurnId;
    private String winnerId;

    /**
     * Constructor method for current game state
     * @param player1Id the first player ID
     * @param player2Id the second player ID
     */
    public TTTGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.board = new char[3][3];
        this.currentTurnId = player1Id;
    }

    /**
     * Method for determining who won the game
     * Check if board is full for tie condition as well
     */
    public void checkWinner() {
        if ((board[0][0] == 'x' && board[0][1] == 'x' && board[0][2] == 'x') || (board[1][0] == 'x' && board[1][1] == 'x' && board[1][2] == 'x') || (board[2][0] == 'x' && board[2][1] == 'x' && board[2][2] == 'x') || (board[0][0] == 'x' && board[1][0] == 'x' && board[2][0] == 'x') || (board[0][1] == 'x' && board[1][1] == 'x' && board[2][1] == 'x') || (board[0][2] == 'x' && board[1][2] == 'x' && board[2][2] == 'x') || (board[0][0] == 'x' && board[1][1] == 'x' && board[2][2] == 'x') || (board[2][0] == 'x' && board[1][1] == 'x' && board[0][2] == 'x')) {
            winnerId = player1Id;
            return;
        }
        if ((board[0][0] == 'o' && board[0][1] == 'o' && board[0][2] == 'o') || (board[1][0] == 'o' && board[1][1] == 'o' && board[1][2] == 'o') || (board[2][0] == 'o' && board[2][1] == 'o' && board[2][2] == 'o') || (board[0][0] == 'o' && board[1][0] == 'o' && board[2][0] == 'o') || (board[0][1] == 'o' && board[1][1] == 'o' && board[2][1] == 'o') || (board[0][2] == 'o' && board[1][2] == 'o' && board[2][2] == 'o') || (board[0][0] == 'o' && board[1][1] == 'o' && board[2][2] == 'o') || (board[2][0] == 'o' && board[1][1] == 'o' && board[0][2] == 'o')) {
            winnerId = player2Id;
            return;
        }

        // Check if board is full (tie game)
        int filledCells = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == 'x' || board[i][j] == 'o') {
                    filledCells++;
                }
            }
        }
        if (filledCells == 9) {
            winnerId = "TIE";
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
     * Retrieve the current board
     * @return the current board state
     */
    public char[][] getBoard() {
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
