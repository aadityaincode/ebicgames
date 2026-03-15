package ca.ucalgary.seng300;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles player authentication operations such as login and logout.
 */

public class AuthenticationService {

    private Map <String, Player> registeredPlayers = new HashMap<>(); // email (key) -> Player (value)
    private int nextPlayerId = 0; //increments for each new player


    // Main methods
    /**
     * Registers a new player in the platform.
     * @param username
     * @param email
     * @param password
     * @return the newly created Player if registration succeeds, otherwise null
     */
    public Player register(String username, String email, String password) {
        if (username == null || email == null || password == null ||
        username.isEmpty() || email.isEmpty() || password.isEmpty() ) {
            return null;
        }

        if (registeredPlayers.containsKey(email)) {
            return null;
        }

        int playerId = createPlayerId();
        Player player = new Player (playerId);
        player.updateUsername(username);
        player.updateEmail(email);
        player.updatePassword(password);
        registeredPlayers.put(email, player);

        return player;
    }

    /**
     * Authenticates a player using email and password.
     * @param email
     * @param password
     * @return the authenticated Player, or null if authentication fails
     */
    public Player login(String email, String password) {
        if (email == null || password == null || email.isEmpty() || password.isEmpty() ) {
        return null;
        }

        Player player = registeredPlayers.get(email);

        if (player == null) {
            return null;
        }

        if (!password.equals(player.getPassword())) {
            return null;
        }

        return player;
    }

    /**
     * Logs a player out of the platform.
     * @param player the player to log out
     */
    public void logout(Player player){

    }

    /**
     * Checks whether a player is currently authenticated
     * @param player the player to check
     * @return true if the player is authenticated, false otherwise
     */
    public boolean isAuthenticated(Player player){
        return false;
    }


    // Helper methods

    /**
     * Creates a unique player ID.
     *
     * @return the generated player ID
     */

    private int createPlayerId() {
        nextPlayerId++;
        return nextPlayerId;
    }

}