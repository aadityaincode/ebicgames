package ca.ucalgary.seng300;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages active player sessions on the platform.
 */
public class PlatformSessionManager {

    private Map <String, Player> activeSessions = new HashMap<>();

    /**
     * Creates a new session for a player
     * @param sessionId (unique session identifier)
     * @param player (player starting the session)
     */
    public void createSession(String sessionId, Player player){

    }

    /**
     * Ends an active session.
     * @param sessionId (session to terminate)
     */
    public void endSession(String sessionId){

    }

    /**
     * Checks if a session is active
     * @param sessionId (session identifier)
     * @return true if session is active
     */
    public boolean isSessionActive(String sessionId){
        return false;
    }

    /**
     * Gets the player associated with a session.
     * @param sessionId (session identifier)
     * @return Player if session exists, otherwise null
     */
    public Player getPlayer(String sessionId){
        return null;
    }
}
