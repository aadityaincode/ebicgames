package ca.ucalgary.seng300.game.engine;
import ca.ucalgary.seng300.game.state.RPSGameState;
import ca.ucalgary.seng300.domain.Player;

/**
 * Game engine for rock paper scissors
 * @author Quinn Schulz (quinn.schulz@ucalgary.ca) & Danny Nguyen (danny.nguyen2@ucalgary.ca)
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
        newState.setWinnerId(null);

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
            else { newState.setWinnerId(newState.getPlayer1Move() + "," + newState.getPlayer2Move()); }

            // Reset moves because round completed/evaluated
            newState.setPlayer1Move(null);
            newState.setPlayer2Move(null);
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

    @Override
    public boolean evaluateEnd(Object state) {
        RPSGameState gameState = (RPSGameState) state;
        return gameState.getWinnerId() != null;
    }

    @Override
    public String getWinnerId(Object state) {
        return ((RPSGameState) state).getWinnerId();
    }

    @Override
    public String getNextPlayerId(Object state) {
        return ((RPSGameState) state).getCurrentTurnId();
    }

    @Override
    public String getGameType() {
        return "RPS";
    }
}
