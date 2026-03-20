package ca.ucalgary.seng300.GameEngines;

import ca.ucalgary.seng300.GameStates.CFourGameState;
import ca.ucalgary.seng300.Player;

/**
 * Game engine for connect four
 * @author Quinn Schulz  (quinn.schulz@ucalgary.ca)
 * @version 1.0
 */

public class CFourGameEngine implements GameEngine {

    private static final int ROWS = 6;
    private static final int COLS = 6;

    @Override
    public Object createInitialState(Player[] players) {
        return new CFourGameState(
            String.valueOf(players[0].getPlayerId()), String.valueOf(players[1].getPlayerId())
        );
    }

    /**
     * move format: "playerId:col"
     * @param move the input move
     * @param state the current state of the game
     * @return
     */
    @Override
    public Object applyMove(String move, Object state) {
        CFourGameState gameState = (CFourGameState) state;
        int col = parseColumn(move);

        int[][] board = gameState.getBoard();
        for (int row = ROWS - 1; row >= 0; row--){
            if (board[row][col] == 0){
                int piece;
                if (gameState.getCurrentTurnId().equals(gameState.getPlayer1Id())) {
                    piece = 1;
                } else {
                    piece = 0;
                }
                board[row][col] = piece;
                break;
            }
        }
        String winnerId = checkWinner(gameState);
        if (winnerId != null) {
            gameState.setWinnerId(winnerId);
        } else if (isBoardFull(board)) {
            gameState.setWinnerId("TIE");
        } else {
            String nextTurn;
            if (gameState.getCurrentTurnId().equals(gameState.getPlayer1Id())) {
                nextTurn = gameState.getPlayer2Id();
            } else {
                nextTurn = gameState.getPlayer1Id();
            }
            gameState.setCurrentTurnId(nextTurn);
        }
        return gameState;
    }

    @Override
    public boolean validateMove(String move, Object state) {
        return false;
    }

    @Override
    public boolean evaluateEnd(Object state) {
        return false;
    }

    @Override
    public String getWinnerId(Object state) {
        return "";
    }

    @Override
    public String getNextPlayerId(Object state) {
        return "";
    }

    @Override
    public String getGameType() {
        return "";
    }

    // Helper functions

    private int parseColumn(String move) {
        return Integer.parseInt(move.split(":", 2)[1].trim());
    }

    private boolean isBoardFull(int[][] board){
        for (int col = 0; col < COLS; col++){
            if (board[0][col] == 0) return false;
        }
        return true;
    }

    private String checkWinner(CFourGameState gameState) {
        return null;
    }
}
