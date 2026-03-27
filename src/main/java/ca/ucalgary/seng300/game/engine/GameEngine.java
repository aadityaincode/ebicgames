package ca.ucalgary.seng300.game.engine;

import ca.ucalgary.seng300.domain.Player;

/**
 * Backend service mainly for handling the validation of moves
 * @author Danny Nguyen (danny.nguyen2@ucalgary.ca)
 * @version 1.1
 */

public interface GameEngine {
    String getSessionId();
    Player[] getPlayers();
}
