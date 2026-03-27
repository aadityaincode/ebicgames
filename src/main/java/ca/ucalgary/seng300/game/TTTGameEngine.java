package ca.ucalgary.seng300.game;

import ca.ucalgary.seng300.domain.*;

import java.util.ArrayList;

public class TTTGameEngine implements GameEngine {

    @Override
    public String getSessionId() {
        return "";
    }

    @Override
    public ArrayList<Player> getPlayers() {
        return null;
    }

    @Override
    public GameStateUpdate submitMove(int playerId, String move) {
        return null;
    }
}
