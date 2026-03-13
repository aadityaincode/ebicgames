package ca.ucalgary.seng300;

/**
 * Backend service mainly for handling the validation of moves
 * @author Danny Nguyen (danny.nguyen2@ucalgary.ca)
 * @version 1.0
 */
public abstract class GameEngine {

    /**
     * Creates the initial state of the current game.
     * @param players the players that are playing the game
     * @return the initial state for a game
     */
    // public abstract State createInitialState(Player[] players) {};

    /**
     * Validates a move based on the current state of the game and an input move
     * @param state the current state of the game
     * @param move the input move
     * @return a boolean on whether the move is valid for the game
     */
    // public abstract boolean validateMove(State state, Move move) {};

    /**
     * Applies the move to the state and passes it back
     * @param state the current state of the game
     * @param move the input move
     * @return the modified state of the game
     */
    // public abstract State applyMove(State state, Move move) {};

    /**
     * Evaluates whether the game has ended based on the current state
     * @param state the current state of the game
     * @return whether the game has ended
     */
    // public abstract boolean evaluateEnd(State state) {};
}
