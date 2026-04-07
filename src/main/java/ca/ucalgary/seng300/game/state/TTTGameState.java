package ca.ucalgary.seng300.game.state;

/**
 * Game state object for tic tac toe
 * @author Danny Nguyen (danny.nguyen2@ucalgary.ca)
 * @version 1.0
 */

public class TTTGameState {
    private final String player1Id;
    private final String player2Id;
    private final char[][] board;
    private String currentTurnId;
    private String winnerId;

    public TTTGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.board = new char[3][3];
        this.currentTurnId = player1Id;
    }

    public char[][] getBoard() {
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

    public void checkWinner() {
        if (
                (board[0][0] == 'x' && board[0][1] == 'x' && board[0][2] == 'x') ||
                        (board[1][0] == 'x' && board[1][1] == 'x' && board[1][2] == 'x') ||
                        (board[2][0] == 'x' && board[2][1] == 'x' && board[2][2] == 'x') ||
                        (board[0][0] == 'x' && board[1][0] == 'x' && board[2][0] == 'x') ||
                        (board[0][1] == 'x' && board[1][1] == 'x' && board[2][1] == 'x') ||
                        (board[0][2] == 'x' && board[1][2] == 'x' && board[2][2] == 'x') ||
                        (board[0][0] == 'x' && board[1][1] == 'x' && board[2][2] == 'x') ||
                        (board[2][0] == 'x' && board[1][1] == 'x' && board[0][2] == 'x')
        ) {
            winnerId = player1Id;
            return;
        }

        if (
                (board[0][0] == 'o' && board[0][1] == 'o' && board[0][2] == 'o') ||
                        (board[1][0] == 'o' && board[1][1] == 'o' && board[1][2] == 'o') ||
                        (board[2][0] == 'o' && board[2][1] == 'o' && board[2][2] == 'o') ||
                        (board[0][0] == 'o' && board[1][0] == 'o' && board[2][0] == 'o') ||
                        (board[0][1] == 'o' && board[1][1] == 'o' && board[2][1] == 'o') ||
                        (board[0][2] == 'o' && board[1][2] == 'o' && board[2][2] == 'o') ||
                        (board[0][0] == 'o' && board[1][1] == 'o' && board[2][2] == 'o') ||
                        (board[2][0] == 'o' && board[1][1] == 'o' && board[0][2] == 'o')
        ) {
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
}
