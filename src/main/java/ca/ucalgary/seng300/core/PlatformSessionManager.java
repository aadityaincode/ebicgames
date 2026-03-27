package ca.ucalgary.seng300.core;
import ca.ucalgary.seng300.domain.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages active player sessions on the platform.
 */
public class PlatformSessionManager {

    private final Map<String, Player[]> activeSessions = new HashMap<>(); // sessionId -> Player

    /**
     * Creates a new session for a player
     *
     * @param player the player starting the session
     * @return generated sessionId
     */
    public String createSession(Player player, Player player2) {

        if (player == null || player2 == null) {
            return null;
        }

        Player[] Players = {player, player2};

        String sessionId = UUID.randomUUID().toString();
        activeSessions.put(sessionId, Players);
        return sessionId;
    }

    /**
     * Ends an active session.
     *
     * @param sessionId session to terminate
     */
    public void endSession(String sessionId) {
        if (sessionId == null) {
            return;
        }

        activeSessions.remove(sessionId);
    }

    /**
     * Checks if a session is active
     *
     * @param sessionId session identifier
     * @return true if session is active, otherwise false
     */
    public boolean isSessionActive(String sessionId) {
        if (sessionId == null || !activeSessions.containsKey(sessionId)) {
            return false;
        }
        return true;
    }

    /**
     * Gets the player associated with a session.
     *
     * @param sessionId (session identifier)
     * @return Player if session exists, otherwise null
     */
    public Player[] getPlayers(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        return activeSessions.get(sessionId);
    }


    /**
     * This method allows retrieving a sessionId from a Player.
     * It can be used for checking existing sessions or enforcing session policies.
     *
     * @param player the player to search for
     * @return sessionId if found, otherwise null
     */
    public String getSessionId(Player player, int PlayerNum) {
        if (player == null) {
            return null;
        }
        for (Map.Entry<String, Player[]> entry : activeSessions.entrySet()) {
            for (Player SearchPlayer : entry.getValue()) {
                if (SearchPlayer.equals(player)) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }
}