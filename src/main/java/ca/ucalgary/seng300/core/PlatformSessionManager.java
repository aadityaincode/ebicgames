package ca.ucalgary.seng300.core;

import ca.ucalgary.seng300.domain.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Primary service for handling active sessions on the platform
 * Sessions are used to represent each active player's online status
 * @version 1.1
 */

public class PlatformSessionManager {
    private final Map<String, Player> activeSessions = new HashMap<>();

    /**
     * Creates a new session for a player
     * @param player the player starting the session
     * @return generated sessionId
     */
    public String createSession(Player player) {
        if (player != null) {
            String sessionId = UUID.randomUUID().toString();
            activeSessions.put(sessionId, player);
            return sessionId;
        }
        return null;
    }

    /**
     * Ends an active player session
     * @param sessionId session to terminate
     */
    public void endSession(String sessionId) {
        if (sessionId != null) {
            activeSessions.remove(sessionId);
        }
    }

    /**
     * Checks if a session is active using a session ID
     * @param sessionId session identifier
     * @return true if session is active, otherwise false
     */
    public boolean isSessionActive(String sessionId) {
        return sessionId != null && activeSessions.containsKey(sessionId);
    }

    /**
     * Gets the player associated with a session
     * @param sessionId session identifier
     * @return player if session exists, otherwise null
     */
    public Player getPlayer(String sessionId) {
        if (sessionId != null) {
            return activeSessions.get(sessionId);
        }
        return null;
    }

    /**
     * Allows retrieving a sessionId from a given player instance
     * @param player the player to search for
     * @return sessionId if found, otherwise null
     */
    public String getSessionId(Player player) {
        if (player != null) {
            for (Map.Entry<String, Player> entry : activeSessions.entrySet()) {
                if (entry.getValue().equals(player)) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }
}