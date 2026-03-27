package ca.ucalgary.seng300.game.engine;

import ca.ucalgary.seng300.game.state.CFourGameState;
import ca.ucalgary.seng300.domain.Player;

import java.util.ArrayList;

/**
 * Game engine for connect four
 * @author Quinn Schulz  (quinn.schulz@ucalgary.ca)
 * @version 1.0
 */

public class CFourGameEngine implements GameEngine {
    private String sessionId;
    private ArrayList<Player> players;

    // Constructor
    public CFourGameEngine(String sessionId, ArrayList<Player> players) {
        this.sessionId = sessionId;
        this.players = players;
    }

    // Get session ID
    @Override
    public String getSessionId() {
        return sessionId;
    }

    // Get players playing the game
    @Override
    public ArrayList<Player> getPlayers() {
        return players;
    }
}
