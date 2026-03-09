package ca.ucalgary.seng300;

/**
 * Primary service for handling game sessions using session IDs and players
 * @author Caleb Gacek (caleb.gacek@ucalgary.ca)
 * @version 1.0
 */

public class GameSessionManager {
    /**
     * Initializes the game session that players will join to play a specified game
     * @param roomId the ID representing the room in which the session will take place
     * @param gameType the type of game that will be played
     */
    public void startSession(String roomId, String gameType) {

    }

    /**
     * Takes a player's move and returns an event to be processed by the platform core
     * @param sessionId the ID representing the session in which the move is being played
     * @param playerId the ID of the player making the move
     * @param move a string representing the move made by the player
     * @return an event to be processed, representing the game after the move is made
     */
    public GameStateUpdate submitMove(String sessionId, String playerId, String move) {
        return new GameStateUpdate();
    }

    /**
     * Concludes a specified session containing the players of a game
     * @param sessionId the ID representing the session that will be closing
     */
    public void endSession(String sessionId) {

    }
}
