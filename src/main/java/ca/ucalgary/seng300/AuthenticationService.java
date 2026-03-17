package ca.ucalgary.seng300;

import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

/**
 * Handles player authentication operations such as registration, login and logout.
 */

public class AuthenticationService {

    private Map <String, Player> registeredPlayers = new HashMap<>(); // email (key) -> Player (value)
    private int nextPlayerId = 0; //increments for each new player

    private Set <Player> authenticatedPlayers = new HashSet<>();


    // Main methods
    /**
     * Registers a new player in the platform.
     * Validates the provided username, email, and password before creating a new Player.
     * Usernames must be unique (case-insensitive), and emails must not already be registered.
     * @param username the desired username
     * @param email the player's email
     * @param password the desired password
     * @return the newly created Player if registration succeeds, otherwise null
     */
    public Player register(String username, String email, String password) {
        if (username == null || email == null || password == null ||
        username.isEmpty() || email.isEmpty() || password.isEmpty() ) {
            return null;
        }

        if (!isValidEmail(email)) {
            return null;
        }

        if (!isValidUsername(username)) {
            return null;
        }

        if (isUsernameTaken(username)) {
            return null;
        }

        if (!isValidPassword(password)) {
            return null;
        }

        if (registeredPlayers.containsKey(email)) {
            return null;
        }

        int playerId = createPlayerId();
        Player player = new Player (playerId);
        player.updateUsername(username);
        player.updateEmail(email);
        player.setPassword(password);
        registeredPlayers.put(email, player);

        return player;
    }

    /**
     * Authenticates a player using email and password.
     * @param email the player's email
     * @param password the player's password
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

        authenticatedPlayers.add(player);
        return player;
    }

    /**
     * Logs a player out of the platform.
     * @param player the player to log out
     */
    public void logout(Player player){
        if (player != null) {
            authenticatedPlayers.remove(player);
        }
    }

    /**
     * Checks whether a player is currently authenticated
     * @param player the player to check
     * @return true if the player is authenticated, false otherwise
     */
    public boolean isAuthenticated(Player player){
        return authenticatedPlayers.contains(player);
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

    /**
     * Validates username requirements:
     * - length 3-15
     * - allowed chars: a-z, A-Z, 0-9, dot, underscore, hyphen
     *
     * @param username
     * @return true if valid, false otherwise
     */
    private boolean isValidUsername(String username) {
        if (username == null || username.length() < 3 || username.length() > 15) {
            return false;
        }

        for (int i = 0; i < username.length(); i++) {
            char ch = username.charAt(i);

            if (!(Character.isLetterOrDigit(ch) || ch == '.' || ch == '_' || ch == '-')) {
                return false;
            }
        }

        return true;
    }


    /**
     * Checks if a username already exists (case-insensitive).
     *
     * @param username the username to check
     * @return true if taken, false otherwise
     */
    private boolean isUsernameTaken(String username) {
        for (Player player : registeredPlayers.values()) {
            if (player.getUsername() != null &&
                    player.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validates password requirements:
     * - length 6-15
     * - printable ASCII 32-126
     * - at least one letter
     * - at least one number
     */
    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 6 || password.length() > 15) {
            return false;
        }

        boolean hasLetter = false;
        boolean hasDigit = false;

        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);

            if (ch < 32 || ch > 126) {
                return false;
            }

            if (Character.isLetter(ch)) {
                hasLetter = true;
            }

            if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }

        return hasLetter && hasDigit;
    }


    /**
     * Validates basic email format.
     * Checks that the email contains '@', '.', and has no whitespace.
     *
     * @param email the email to validate
     * @return true if the email format is valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".") && !email.contains(" ");
    }
}