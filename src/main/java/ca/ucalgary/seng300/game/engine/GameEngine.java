package ca.ucalgary.seng300.game.engine;

import ca.ucalgary.seng300.domain.Player;

/**
 * Backend service mainly for handling the validation of moves
 * @author Danny Nguyen (danny.nguyen2@ucalgary.ca)
 * @version 1.1
 */

public interface GameEngine {
    /**
     * Creates the initial state of the current game.
     * @param players the players that are playing the game
     * @return the initial state for a game
     */
    Object createInitialState(Player[] players);

    /**
     * Applies the move to the state and passes it back
     * @param state the current state of the game
     * @param move the input move
     * @return the modified state of the game
     */
    Object applyMove(String move, Object state);

    /**
     * Validates a move based on the current state of the game and an input move
     * Note: disabled to follow design principles (RPSEngine, talk to Danny for info)
     * @param state the current state of the game
     * @param move the input move
     * @return a boolean on whether the move is valid for the game
     */
    boolean validateMove(String move, Object state);

    /**
     * Evaluates whether the game has ended based on the current state
     * @param state the current state of the game
     * @return whether the game has ended
     */
    boolean evaluateEnd(Object state);

    // getter functions

    String getWinnerId(Object state);

    // rps doesn't need a "next" player
    String getNextPlayerId(Object state);

    String getGameType();
}
