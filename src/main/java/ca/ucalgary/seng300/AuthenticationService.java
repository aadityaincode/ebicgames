package ca.ucalgary.seng300;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Handles player authentication operations such as registration, login and logout.
 */

public class AuthenticationService {

    private Map<String, Player> registeredPlayers = new HashMap<>(); // username (key) -> Player (value)
    private int nextPlayerId = 0; //increments for each new player

    private Set<Player> authenticatedPlayers = new HashSet<>();


    // Main methods

    /**
     * Registers a new player in the platform.
     * Validates the provided username, and password before creating a new Player.
     * Usernames must be unique (case-insensitive).
     *
     * @param username the desired username
     * @param password the desired password
     * @return the newly created Player if registration succeeds, otherwise null
     */
    public Player register(String username, String password) {
        if (username == null || password == null ||
                username.isEmpty() || password.isEmpty()) {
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

        if (credentialExistsInAuthDatabase(
                username,
                "src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json")) {
            return null;
        }

        int playerId = createPlayerId();
        Player player = new Player(playerId);
        player.updateUsername(username);
        player.setPassword(password);

        //make username case-insensitive
        String normalizedUsername = username.toLowerCase();
        registeredPlayers.put(normalizedUsername, player);

        try {
            boolean saved = addCredentialToAuthDatabase(playerId, username, password,
                    "src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json");
            if (!saved) {
                registeredPlayers.remove(normalizedUsername);
                return null;
            }
        } catch (IOException e) {
            registeredPlayers.remove(normalizedUsername);
            return null;
        }

        return player;
    }

    /**
     * Authenticates a player using username and password.
     *
     * @param username the player's username
     * @param password the player's password
     * @return the authenticated Player, or null if authentication fails
     */
    public Player login(String username, String password) {
        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            return null;
        }

        boolean valid = authenticateFromAuthDatabase(
                username,
                password,
                "src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json"
        );

        if (!valid) {
            return null;
        }

        String normalizedUsername = username.toLowerCase();
        Player player = registeredPlayers.get(normalizedUsername);

        if (player == null) {
            player = new Player(createPlayerId());
            player.updateUsername(username);
            player.setPassword(password);
            registeredPlayers.put(normalizedUsername, player);
        }

        authenticatedPlayers.add(player);
        return player;
    }

    /**
     * Logs a player out of the platform.
     *
     * @param player the player to log out
     */
    public void logout(Player player) {
        if (player != null) {
            authenticatedPlayers.remove(player);
        }
    }

    /**
     * Checks whether a player is currently authenticated
     *
     * @param player the player to check
     * @return true if the player is authenticated, false otherwise
     */
    public boolean isAuthenticated(Player player) {
        return authenticatedPlayers.contains(player);
    }

    /**
     * Validates credentials against the auth database JSON.
     */
    public boolean authenticateFromAuthDatabase(String username, String password, String filePath) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return false;
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File(filePath));
            JsonNode credentials = root.get("credentials");

            if (!(credentials instanceof ArrayNode credentialArray)) {
                return false;
            }

            for (JsonNode credential : credentialArray) {
                String storedUsername = credential.path("username").asText("");
                if (storedUsername.equalsIgnoreCase(username)) {
                    String storedPassword = credential.path("hashedPassword").asText("");
                    return !storedPassword.isBlank() && storedPassword.equals(password);
                }
            }
        } catch (IOException ignored) {
            return false;
        }

        return false;
    }

    /**
     * Checks whether a username already exists in auth database.
     */
    public boolean credentialExistsInAuthDatabase(String username, String filePath) {
        if (username == null || username.isBlank()) {
            return false;
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File(filePath));
            JsonNode credentials = root.get("credentials");

            if (!(credentials instanceof ArrayNode credentialArray)) {
                return false;
            }

            for (JsonNode credential : credentialArray) {
                String storedUsername = credential.path("username").asText("");
                if (storedUsername.equalsIgnoreCase(username)) {
                    return true;
                }
            }
        } catch (IOException ignored) {
            return false;
        }

        return false;
    }

    /**
     * Appends a credential entry to auth database.
     */
    public boolean addCredentialToAuthDatabase(int playerId, String username, String hashedPassword, String filePath) throws IOException {
        if (username == null || username.isBlank() || hashedPassword == null || hashedPassword.isBlank()) {
            return false;
        }

        if (credentialExistsInAuthDatabase(username, filePath)) {
            return false;
        }

        ObjectMapper mapper = new ObjectMapper();
        File file = new File(filePath);
        JsonNode root = mapper.readTree(file);
        JsonNode credentialsNode = root.get("credentials");

        if (!(credentialsNode instanceof ArrayNode credentialsArray)) {
            return false;
        }

        ObjectNode credential = mapper.createObjectNode();
        credential.put("playerId", playerId);
        credential.put("username", username);
        credential.put("hashedPassword", hashedPassword);

        credentialsArray.add(credential);
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, root);
        return true;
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
}