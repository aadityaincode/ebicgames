package ca.ucalgary.seng300.game.engine;
import ca.ucalgary.seng300.game.state.RPSGameState;
import ca.ucalgary.seng300.domain.Player;

/**
 * Game engine for rock paper scissors
 * @author Quinn Schulz (quinn.schulz@ucalgary.ca) & Danny Nguyen (danny.nguyen2@ucalgary.ca)
 * @version 1.1
 */

public class RPSGameEngine implements GameEngine {

    @Override
    public Object createInitialState(Player[] players) {
        return new RPSGameState(String.valueOf(players[0].getPlayerId()), String.valueOf(players[1].getPlayerId()));
    }

    /*
     Danny's Note:
     For RPS, there's no need to make a separate validateMove logic, so just apply the move. This works because
     I'm assuming that the frontend will only have the button for rock, paper, or scissors specifically. */
     /**
     * 
     * For people who are using this, do "player1Move, player2Move", so pass the move parameter
     * as "Rock, Paper" or "Scissors, Scissors"
     */
    @Override
    public Object applyMove(String move, Object state) {
        String[] moves = move.split(",");
        RPSGameState newState = (RPSGameState) state;
        newState.setPlayer1Move(moves[0]);
        newState.setPlayer2Move(moves[1]);
        newState.checkWinner();

        int[] wins = newState.getWins();
        if (wins[0] == 2) {
            newState.setWinnerId(newState.getPlayer1Id());
        } else if (wins[1] == 2) {
            newState.setWinnerId(newState.getPlayer2Id());
        }
        return newState;
    }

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
        return "";
    }
    //TODO this one doesn't make sense for rps, as there's no need to take turns in rps, we just wait for both to be submitted


    @Override
    public String getGameType() {
        return "rps";
    }
}
