package ca.ucalgary.seng300.GameEngines;

import ca.ucalgary.seng300.Player;

/**
 * Game engine for rock paper scissors
 * @author Quinn Schulz  (quinn.schulz@ucalgary.ca)
 * @version 1.0
 */

public class RPSGameEngine implements GameEngine {

    @Override
    public Object createInitialState(Player[] players) {
        return null;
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
