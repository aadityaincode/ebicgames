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
        String[] moves = move.split(",");
        RPSGameState newState = (RPSGameState) state;
        if (moves[0] == newState.getPlayer1Id()) {
            newState.setPlayer1Move(moves[1]);
            newState.setCurrentTurnId(newState.getPlayer2Id());
            // no change after this, since player 2 isn't applied yet
        } else {
            newState.setPlayer2Move(moves[1]);
            newState.checkWinner();
            int[] wins = newState.getWins();
            if (wins[0] == 2) {
                newState.setWinnerId(newState.getPlayer1Id());
            } else if (wins[1] == 2) {
                newState.setWinnerId(newState.getPlayer2Id());
            }
            newState.setPlayer1Move(null);
            newState.setPlayer2Move(null);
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
        String[] split = move.split(",");
        if (split.length < 2) {
            return false;
        }
        boolean p1Valid = split[0].equals("Rock") || split[0].equals("Paper") || split[0].equals("Scissors");
        boolean p2Valid = split[1].equals("Rock") || split[1].equals("Paper") || split[1].equals("Scissors");
        return p1Valid && p2Valid;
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
