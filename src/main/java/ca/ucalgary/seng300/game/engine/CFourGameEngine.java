package ca.ucalgary.seng300.game.engine;

import ca.ucalgary.seng300.game.state.CFourGameState;
import ca.ucalgary.seng300.domain.Player;

/**
 * Game engine for connect four
 * @author Quinn Schulz  (quinn.schulz@ucalgary.ca)
 * @version 1.0
 */

public class CFourGameEngine implements GameEngine {

    private static final int ROWS = 6;
    private static final int COLS = 7;

    /**
     * Initilizes the CFourGameState
     * @param players the two players that are playing the game
     * @return CFourGameState
     */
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
                    piece = 2;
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

    /**
     * Validate the input move given the current game state
     * @param move the input move
     * @param state the current state of the game
     * @return true if the input move is valid, false otherwise
     */
    @Override
    public boolean validateMove(String move, Object state) {
        if (move == null) return false;

        CFourGameState gameState = (CFourGameState) state;

        String[] parts = move.split(":", 2);
        if (parts.length != 2) return false;

        if (!parts[0].trim().equals(gameState.getCurrentTurnId())) return false;

        int col;
        try{
            col = Integer.parseInt(parts[1].trim());
        }catch (NumberFormatException e){
            return false;
        }

        if (col < 0 || col >= COLS) return false;

        return gameState.getBoard()[0][col] == 0;
    }

    /**
     * Returns true if the game is over
     * @param state the current state of the game
     * @return boolean
     */
    @Override
    public boolean evaluateEnd(Object state) {
        CFourGameState gameState = (CFourGameState) state;
        return gameState.getWinnerId() != null;
    }

    /**
     * Returns the winners playerId
     * @param state
     * @return String winnerId
     */
    @Override
    public String getWinnerId(Object state) {
        return ((CFourGameState) state).getWinnerId();
    }

    /**
     * Returns the next playerId (Note this returns the next playerId not the current due to when it is called;
     * see GameSessionManager - submitMove()
     * @param state
     * @return String playerId
     */
    @Override
    public String getNextPlayerId(Object state) {
        return ((CFourGameState) state).getCurrentTurnId();
    }

    /**
     * Returns the game type - "cfour"
     * @return String
     */
    @Override
    public String getGameType() {
        return "cfour";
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

    /**
     * Helper function to check for a winner given a gameState
     * @param gameState
     * @return playerId of winner (in the case that there is one) or null otherwise
     */
    private String checkWinner(CFourGameState gameState) {
        int[][] board = gameState.getBoard();
        for (int row = 0; row < ROWS; row++){
            for (int col = 0; col < COLS; col++){
                int piece = board[row][col];
                if (piece == 0)continue;

                //Check horizontal win
                if (col + 3 < COLS &&
                    piece == board[row][col + 1] && piece == board[row][col + 2] && piece == board[row][col + 3]){
                    return pieceToPlayerId(piece, gameState);
                }
                //Check vertical win
                if (row + 3 < ROWS &&
                    piece == board[row + 1][col] && piece == board[row + 2][col] && piece == board[row + 3][col]){
                    return pieceToPlayerId(piece, gameState);
                }
                //Check diagonal down right win
                if (row + 3 < ROWS && col + 3 < COLS &&
                    piece == board[row + 1][col + 1]
                        && piece == board[row + 2][col + 2]
                        && piece == board[row + 3][col + 3]){
                    return pieceToPlayerId(piece, gameState);
                }
                //Check diagonal down left win
                if (row + 3 < ROWS && col - 3 >= 0 &&
                    piece == board[row+1][col-1] &&
                        piece == board[row+2][col-2] &&
                        piece == board[row+3][col-3]){
                    return pieceToPlayerId(piece, gameState);
                }
            }
        }
        return null;
    }

    private String pieceToPlayerId(int piece, CFourGameState gameState) {
        if(piece == 1){
            return gameState.getPlayer1Id();
        }else{
            return gameState.getPlayer2Id();
        }
    }
}
