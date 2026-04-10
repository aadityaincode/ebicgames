package ca.ucalgary.seng300.game.engine;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.state.TTTGameState;

/**
 * Game engine implementation for tic tac toe
 * @version 1.2
 */

public class TTTGameEngine implements GameEngine {
    /**
     * Create the initial state of the game
     * @param players the players that are playing the game
     * @return respective game state
     */
    @Override
    public Object createInitialState(Player[] players) {
        return new TTTGameState(String.valueOf(players[0].getPlayerId()), String.valueOf(players[1].getPlayerId()));
    }

    /**
     * Apply a move submitted by the current player
     * @param move represents the move played by the player (row,col)
     * @return the modified state of the game after the move
     */
    @Override
    public Object applyMove(String move, Object state) {
        TTTGameState gameState = (TTTGameState) state;
        char[][] board = gameState.getBoard();

        // Determine row and column placement based on moveset
        String[] split = move.split(",");
        int row = Integer.parseInt(split[0]);
        int col = Integer.parseInt(split[1]);

        // Determine if "x" or "o" needs to be placed and update turn
        if (gameState.getCurrentTurnId().equals(gameState.getPlayer1Id())) {
            board[row][col] = 'x';
            gameState.checkWinner();
            if (gameState.getWinnerId() == null) {
                gameState.setCurrentTurnId(gameState.getPlayer2Id());
            }
        } else {
            board[row][col] = 'o';
            gameState.checkWinner();
            if (gameState.getWinnerId() == null) {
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
        char[][] board = ((TTTGameState) state).getBoard();
        if (move == null) {
            return false;
        }

        // Determine row and column placement based on moveset
        String[] split = move.split(",");
        int row = Integer.parseInt(split[0]);
        int col = Integer.parseInt(split[1]);
        return board[row][col] == '\u0000';
    }

    /**
     * Evaluate if the game is in a finished state
     * @param state the current state of the game
     * @return true if game has ended, otherwise false
     */
    @Override
    public boolean evaluateEnd(Object state) {
        return ((TTTGameState) state).getWinnerId() != null;
    }



    /**
     * Retrieve the winner ID
     * @param state the game state
     * @return the winner ID
     */
    @Override
    public String getWinnerId(Object state) {
        return ((TTTGameState) state).getWinnerId();
    }

    /**
     * Retrieve the next player ID (NOTE: RPS implementation may differ)
     * @param state the game state
     * @return the player ID who is going next
     */
    @Override
    public String getNextPlayerId(Object state) {
        return ((TTTGameState) state).getCurrentTurnId();
    }

    /**
     * Retrieve the current game type
     * @return the game type of the implementing game
     */
    @Override
    public String getGameType() {
        return "TicTacToe";
    }
}