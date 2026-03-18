package ca.ucalgary.seng300.GameEngines;

import ca.ucalgary.seng300.Player;

public class ConnectFourGameEngine implements GameEngine {

    @Override
    public Object createInitialState(Player[] players) {
        return null;
    }

    @Override
    public Object applyMove(String move, String state) {
        return null;
    }

    @Override
    public boolean validateMove(String move, String state) {
        return false;
    }

    @Override
    public boolean evaluateEnd(String state) {
        return false;
    }
}
