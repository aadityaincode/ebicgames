package ca.ucalgary.seng300.game.engine;

import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.game.state.CFourGameState;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.state.RPSGameState;
import ca.ucalgary.seng300.game.state.TTTGameState;

/**
 * Game engine for connect four
 * @author Quinn Schulz (quinn.schulz@ucalgary.ca)
 * @version 1.2
 */

public class CFourGameEngine implements GameEngine {
    private static final int ROWS = 6;
    private static final int COLS = 7;

    /**
     * Create the initial state of the game
     * @param players the players that are playing the game
     * @return respective game state
     */
    @Override
    public Object createInitialState(Player[] players) {
        return new CFourGameState(String.valueOf(players[0].getPlayerId()), String.valueOf(players[1].getPlayerId()));
    }

    /**
     * Apply a move submitted by the current player
     * @param move represents the move played by the player (row,col)
     * @return the modified state of the game after the move
     */
    @Override
    public Object applyMove(String move, Object state) {
        CFourGameState gameState = (CFourGameState) state;
        String[] moves = move.split(",");

        // Place piece in designated column
        int[][] board = gameState.getBoard();
        for (int row = ROWS - 1; row >= 0; row--){
            if (board[row][Integer.parseInt(moves[1])] == 0){
                int piece;
                if (gameState.getCurrentTurnId().equals(gameState.getPlayer1Id())) {
                    piece = 1;
                } else {
                    piece = 2;
                }
                board[row][Integer.parseInt(moves[1])] = piece;
                break;
            }
        }
        gameState.setWinnerId(gameState.checkWinner());

        if (gameState.getWinnerId() == null) {
            if (gameState.getCurrentTurnId().equals(gameState.getPlayer1Id())) {
                gameState.setCurrentTurnId(gameState.getPlayer2Id());
            } else {
                gameState.setCurrentTurnId(gameState.getPlayer1Id());
            }
        }
        return gameState;
    }

    /**
     * Additional method for validating a move
     * @param move represents the move played by the player (row,col)
     * @param state the current state of the game
     * @return whether valid or not
     */
    @Override
    public boolean validateMove(String move, Object state) {
        if (move == null) {
            return false;
        }
        CFourGameState gameState = (CFourGameState) state;
        String[] moves = move.split(",");
        int col;

        try {
            col = Integer.parseInt(moves[1]);
        }
        catch (NumberFormatException e) {
            return false;
        }

        // Check current turn and column
        if (!moves[0].trim().equals(gameState.getCurrentTurnId())) {
            return false;
        }
        if (col < 0 || col >= COLS) {
            return false;
        }
        return gameState.getBoard()[0][col] == 0;
    }

    @Override
    public boolean evaluateEnd(Object state) {
        return ((CFourGameState) state).getWinnerId() != null;
    }

    @Override
    public String getWinnerId(Object state) {
        return ((CFourGameState) state).getWinnerId();
    }

    @Override
    public String getNextPlayerId(Object state) {
        return ((CFourGameState) state).getCurrentTurnId();
    }

    @Override
    public String getGameType() {
        return "Connect4";
    }
}
