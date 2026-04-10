package ca.ucalgary.seng300.game.engine;

import ca.ucalgary.seng300.game.state.RPSGameState;
import ca.ucalgary.seng300.domain.Player;

/**
 * Game engine implementation for rock paper scissors
 * @version 1.2
 */

public class RPSGameEngine implements GameEngine {
    /**
     * Create the initial state of the game
     * @param players the players that are playing the game
     * @return respective game state
     */
    @Override
    public Object createInitialState(Player[] players) {
        return new RPSGameState(String.valueOf(players[0].getPlayerId()), String.valueOf(players[1].getPlayerId()));
    }

    /**
     * Apply a move submitted by one of the players. If both players have not yet played, no change in winners.
     * @param move represents the move played by the player (playerId,playerMove)
     * @return the modified state of the game after the move
     */
    @Override
    public Object applyMove(String move, Object state) {
        RPSGameState newState = (RPSGameState) state;

        // Reset moves because round completed/evaluated
        if (newState.getPlayer1Move() != null && newState.getPlayer2Move() != null) {
            newState.setPlayer1Move(null);
            newState.setPlayer2Move(null);
        }

        // Update player moves
        if (newState.getPlayer1Move() == null) {
            newState.setPlayer1Move(move);
        } else {
            if (newState.getPlayer2Move() == null) {
                newState.setPlayer2Move(move);
            }
            newState.checkWinner();
            int[] wins = newState.getWins();
            if (wins[0] == 2) { newState.setWinnerId(newState.getPlayer1Id()); }
            else if (wins[1] == 2) { newState.setWinnerId(newState.getPlayer2Id()); }
        }

        // Update current turn ID
        if (newState.getCurrentTurnId().equals(newState.getPlayer1Id())) {
            newState.setCurrentTurnId(newState.getPlayer2Id());
        } else {
            newState.setCurrentTurnId(newState.getPlayer1Id());
        }
        return newState;
    }

    /**
     * Additional method for validating a move
     * @param move represents the move played by the player (player1Move,player2Move)
     * @param state the current state of the game
     * @return whether valid or not
     */
    @Override
    public boolean validateMove(String move, Object state) {
        if (move == null || move.isEmpty()) {
            return false;
        }
        return move.equals("Rock") || move.equals("Paper") || move.equals("Scissors");
    }

    /**
     * Evaluate if the game is in a finished state
     * @param state the current state of the game
     * @return true if game has ended, otherwise false
     */
    @Override
    public boolean evaluateEnd(Object state) {
        RPSGameState gameState = (RPSGameState) state;
        return gameState.getWinnerId() != null;
    }



    /**
     * Retrieve the winner ID
     * @param state the game state
     * @return the winner ID
     */
    @Override
    public String getWinnerId(Object state) {
        return ((RPSGameState) state).getWinnerId();
    }

    /**
     * Retrieve the next player ID (NOTE: RPS implementation may differ)
     * @param state the game state
     * @return the player ID who is going next
     */
    @Override
    public String getNextPlayerId(Object state) {
        return ((RPSGameState) state).getCurrentTurnId();
    }

    /**
     * Retrieve the current game type
     * @return the game type of the implementing game
     */
    @Override
    public String getGameType() {
        return "RPS";
    }
}