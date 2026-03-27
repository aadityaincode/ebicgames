package ca.ucalgary.seng300.game;

import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;

import java.util.ArrayList;

/**
 * Backend service mainly for handling the validation of moves
 * @author Danny Nguyen (danny.nguyen2@ucalgary.ca)
 * @version 1.1
 */

public interface GameEngine {
    String getSessionId();
    ArrayList<Player> getPlayers();

    // Player makes a move
    GameStateUpdate submitMove(int playerId, String move);
}
