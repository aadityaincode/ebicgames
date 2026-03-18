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

    @Override
    public Object applyMove(String move, Object state) {
        return null;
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
}
