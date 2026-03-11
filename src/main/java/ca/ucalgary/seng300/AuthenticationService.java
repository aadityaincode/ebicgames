package ca.ucalgary.seng300;

/**
 * Handles player authentication operations such as login and logout.
 */

public class AuthenticationService {

    /**
     * Authenticates a player using email and password.
     * @param email
     * @param password
     * @return the authenticated Player, or null if authentication fails
     */

    public Player login(String email, String password) {
        return null;
    }

    /**
     * Logs a player out of the platform.
     * @param player the player to log out
     */
    public void logout(Player player){

    }

    /**
     * Registers a new player in the platform.
     * @param playerId (unique ID in the platform)
     * @param username
     * @param email
     * @param password
     * @return the newly created Player if registration succeeds, otherwise null
     */
    public Player register(String playerId, String username, String email, String password) {
        return null;
    }

    /**
     * Checks whether a player is currently authenticated
     * @param player the player to check
     * @return true if the player is authenticated, false otherwise
     */

    public boolean isAuthenticated(Player player){
        return false;
    }
}