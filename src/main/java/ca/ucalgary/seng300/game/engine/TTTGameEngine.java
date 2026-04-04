package ca.ucalgary.seng300.game.engine;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.state.TTTGameState;

/**
 * Game engine for tic tac toe
 * @author Quinn Schulz (quinn.schulz@ucalgary.ca) & Danny Nguyen (danny.nguyen2@ucalgary.ca)
 * @version 1.1
 */

public class TTTGameEngine implements GameEngine {

    /**
     * Player 1 is 'x', and player 2 is 'o'. Player 1 goes first.
     * @return a new tic-tac-toe game state
     */
    @Override
    public Object createInitialState(Player[] players) {
        return new TTTGameState(String.valueOf(players[0].getPlayerId()), String.valueOf(players[1].getPlayerId()));
    }

    /**
     * Format the move like "row, col", so if a move is attemped at the corner of the board it would be "0, 0".
     * @return the modified state of the game after the move
     */
    @Override
    public Object applyMove(String move, Object state) {
        TTTGameState gameState = (TTTGameState) state;
        char[][] board = gameState.getBoard();
        
        String[] split = move.split(", ");
        int row = Integer.parseInt(split[0]);
        int col = Integer.parseInt(split[1]);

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

        //gameState.checkWinner();

        return gameState;
    }

    public void PlaceRandomTile() {

    }



    /**
     * Format the move like "row, col", so if a move is attemped at the corner of the board it would be "0, 0".
     * @return a boolean on whether the move can be put on the field
     */
    @Override
    public boolean validateMove(String move, Object state) {
        char[][] board = ((TTTGameState) state).getBoard();
        if (move == null) {
            return false;
        }
        String[] split = move.split(", ");
        int row = Integer.parseInt(split[0]);
        int col = Integer.parseInt(split[1]);
        return board[row][col] == '\u0000';
    }

    @Override
    public boolean evaluateEnd(Object state) {
        return ((TTTGameState) state).getWinnerId() != null;
    }

    @Override
    public String getWinnerId(Object state) {
        return ((TTTGameState) state).getWinnerId();
    }

    @Override
    public String getNextPlayerId(Object state) {
        return ((TTTGameState) state).getCurrentTurnId();
    }

    @Override
    public String getGameType() {
        return "ttt";
    }
}
