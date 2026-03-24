package ca.ucalgary.seng300.domain;
import ca.ucalgary.seng300.core.GameSessionManager;

import java.util.List;

/**
 * Represents a state update in a game session that is emitted by game code and consumed by the PlatformCore for player notifications.
 * GameStateUpdate objects are created during gameplay and are used to communicate changes in the game state to relevant players.
 * @see GameSessionManager#submitMove(String, String, String)
 * @author Quinn Schulz
 * @version 1.1
 */

public class GameStateUpdate {
    public Object payload;
    public String sessionId;
    public String status;
    public String activePlayerId;
    public List<String> recipients;

    /**
     * Constructor method for initializing events
     * @param payload the instance to be carried by the event
     * @param sessionId the ID of the active session
     * @param status message to be carried by the event
     * @param activePlayerId the ID of the player triggering the event
     * @param recipients a list of participating players or objects
     */
    public GameStateUpdate(Object payload, String sessionId, String status, String activePlayerId, List<String> recipients) {
        this.payload = payload;
        this.sessionId = sessionId;
        this.status = status;
        this.activePlayerId = activePlayerId;
        this.recipients = recipients;
    }
}
