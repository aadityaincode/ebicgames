package ca.ucalgary.seng300.game.state;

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
        int[][] winGrid = new int[4][4];
        boolean[] whoWon = {false, false};
        for (int i = 0; i < 4; i++) {
            winGrid[0][i] = 0;
            winGrid[i][0] = 0;
        }
        dynamicChecker(winGrid, whoWon, 3, 3, 'x');
        if (whoWon[0]) {
            winnerId = player1Id;
        }
        dynamicChecker(winGrid, whoWon, 3, 3, 'o');
        if (whoWon[1]) {
            winnerId = player2Id;
        }
    }

    private int dynamicChecker(int[][] winGrid, boolean[] whoWon, int row, int col, char symbol) {
        if (row == 1 && col == 1) {
            if (board[row - 1][col - 1] == symbol) {
                winGrid[row][col] = 1;
            } else {
                winGrid[row][col] = 0;
            }
        } else {
            if (board[row - 1][col - 1] == symbol) {
                int largestNeighbor = 0;
                int[] neighbors = new int[3];
                neighbors[0] = dynamicChecker(winGrid, whoWon, row - 1, col, symbol);
                neighbors[1] = dynamicChecker(winGrid, whoWon, row, col - 1, symbol);
                neighbors[2] = dynamicChecker(winGrid, whoWon, row - 1, col - 1, symbol);
                for (int i = 0; i < 3; i++) {
                    if (neighbors[i] > largestNeighbor) {
                        largestNeighbor = neighbors[i];
                    }
                }
                winGrid[row][col] = largestNeighbor + 1;
            } else {
                winGrid[row][col] = 0;
            }
        }
        if (winGrid[row][col] == 3) {
            if (symbol == 'x') {
                whoWon[0] = true;
            } else {
                whoWon[1] = true;
            }
        }
        return winGrid[row][col];
    }
}
