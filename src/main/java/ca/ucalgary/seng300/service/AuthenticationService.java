package ca.ucalgary.seng300.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.domain.Player;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Handles player authentication operations such as registration, login and logout.
 * Method calls are handled by platform core
 * @version 1.2
 */

public class AuthenticationService {
    private static final int MIN_PLAYER_ID = 100;
    private static final int MAX_PLAYER_ID = 10_000;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final Map<String, Player> registeredPlayers = new HashMap<>();
    private final Set<Player> authenticatedPlayers = new HashSet<>();
    private PlatformSessionManager platformSessionManager;
    private PlatformCore platformCore;

    /**
     * Initialize authentication (waits for server to process platform core)
     * Acts as a manual class constructor
     */
    public void initialize(PlatformSessionManager currentSessionManager) {
        this.platformCore = ServerApp.getPlatformCore();
        this.platformSessionManager = currentSessionManager;
    }

    /**
     * Registers a new player in the platform
     * Validates the provided username, and password before creating a new player
     * @param username the desired username
     * @param password the desired password
     * @return the newly created Player if registration succeeds, otherwise null
     */
    public Player register(String username, String password) {
        RegistrationStatus validationStatus = validateRegistrationInput(username, password);
        String trimmedUsername = username.trim();
        if (validationStatus != RegistrationStatus.SUCCESS || isUsernameTaken(trimmedUsername) || credentialExistsInAuthDatabase(trimmedUsername, platformCore.getAuthenticationDatabasePath())) {
            return null;
        }

        // Create a new player ID and update username
        int playerId = createPlayerId();
        Player player = new Player(playerId);
        player.updateUsername(trimmedUsername);
        String hashedPassword;

        // Hash chosen password for database storage
        try {
            hashedPassword = hashedPassword(password);
        } catch (Exception e) {
            return null;
        }
        player.updatePassword(hashedPassword);

        // Attempt to add player credentials to database
        String normalizedUsername = trimmedUsername.toLowerCase();
        registeredPlayers.put(normalizedUsername, player);
        try {
            boolean added = addCredentialToAuthDatabase(playerId, trimmedUsername, hashedPassword, platformCore.getAuthenticationDatabasePath());
            if (!added) {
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
     * Authenticates a player using username and password
     * and creates a platform session
     * @param username the player's username
     * @param password the player's password
     * @return generated sessionId if authentication succeeds, otherwise null
     */
    public String login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String trimmedUsername = username.trim();

        // Create new player object from login
        if (!trimmedUsername.isEmpty() && !password.isEmpty() && authenticateFromAuthDatabase(trimmedUsername, password)) {
            String normalizedUsername = trimmedUsername.toLowerCase();
            Player player = registeredPlayers.get(normalizedUsername);

            // Create player object if not already instantiated
            if (player == null) {
                player = new Player(createPlayerId());
                player.updateUsername(trimmedUsername);
                try {
                    player.updatePassword(hashedPassword(password));
                } catch (Exception e) {
                    return null;
                }
                registeredPlayers.put(normalizedUsername, player);
            }
            // Add to the list of authenticated players
            authenticatedPlayers.add(player);
            return createPlatformSession(player);
        }
        return null;
    }

    /**
     * Logs a player out using sessionId
     * @param sessionId the session to terminate
     */
    public void logout(String sessionId) {
        if (sessionId != null) {
            if (getPlayerBySession(sessionId) != null) {
                authenticatedPlayers.remove(getPlayerBySession(sessionId));
            }
            platformSessionManager.endSession(sessionId);
        }
    }

    /**
     * Creates a platform session for an authenticated player
     * @param player the player to create a session for
     * @return generated sessionId, or null if player is null or not authenticated
     */
    public String createPlatformSession(Player player) {
        if (player == null || !isAuthenticated(player)) {
            return null;
        }
        return platformSessionManager.createSession(player);
    }



    /**
     * Validates credentials against the auth database JSON
     * @param username the string username to be authenticated
     * @param password the string password to be authenticated
     */
    public boolean authenticateFromAuthDatabase(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return false;
        }

        //Create hash from password a user entered
        String enteredHashed;
        try {
            enteredHashed = hashedPassword(password);
        } catch (Exception e) {
            return false;
        }

        // Create new node for JSON database
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File(platformCore.getAuthenticationDatabasePath()));
            JsonNode credentials = root.get("credentials");
            if (!(credentials instanceof ArrayNode credentialArray)) { return false; }

            // Loop through credential array
            for (JsonNode credential : credentialArray) {
                String storedUsername = credential.path("username").asText("");
                if (storedUsername.equalsIgnoreCase(username)) {
                    String storedPassword = credential.path("hashedPassword").asText("");
                    if (storedPassword.equals(password)) {
                        return true;
                    }
                    return !storedPassword.isBlank() && storedPassword.equals(enteredHashed);
                }
            }
        } catch (IOException ignored) {
            return false;
        }
        return false;
    }

    /**
     * Checks whether a username already exists in auth database
     * @param username the string username to be authenticated
     * @param filePath the string filepath to be authenticated
     */
    public boolean credentialExistsInAuthDatabase(String username, String filePath) {
        if (username == null || username.isBlank()) {
            return false;
        }

        // Check existing node for JSON database
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File(filePath));
            JsonNode credentials = root.get("credentials");
            if (!(credentials instanceof ArrayNode credentialArray)) { return false; }

            // Loop through credential array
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
     * Appends a credential entry to auth database
     * @param playerId the player ID
     * @param username the string username
     * @param hashedPassword the hashed password
     * @param filePath the file path
     * @return true if successful, otherwise false
     */
    public boolean addCredentialToAuthDatabase(int playerId, String username, String hashedPassword, String filePath) throws IOException {
        if (username == null || username.isBlank() || hashedPassword == null || hashedPassword.isBlank() || credentialExistsInAuthDatabase(username, filePath)) {
            return false;
        }

        // Create new JSON node
        ObjectMapper mapper = new ObjectMapper();
        File file = new File(filePath);
        JsonNode root = mapper.readTree(file);
        JsonNode credentialsNode = root.get("credentials");
        if (!(credentialsNode instanceof ArrayNode credentialsArray)) { return false; }

        // Update JSON node
        ObjectNode credential = mapper.createObjectNode();
        credential.put("playerId", playerId);
        credential.put("username", username);
        credential.put("hashedPassword", hashedPassword);

        // Add JSON node to player database stub
        credentialsArray.add(credential);
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, root);
        return true;
    }

    /**
     * Updates a credential in the auth database (username and/or password)
     * @param playerId the ID of the player to update
     * @param newUsername the new username (null to keep existing)
     * @param newHashedPassword the new hashed password (null to keep existing)
     * @param filePath the path to the auth database file
     * @return true if update was successful, false otherwise
     */
    public boolean updateCredentialInAuthDatabase(int playerId, String newUsername, String newHashedPassword, String filePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        File file = new File(filePath);
        JsonNode root = mapper.readTree(file);
        JsonNode credentialsNode = root.get("credentials");
        if (!(credentialsNode instanceof ArrayNode credentialsArray)) { return false; }

        // Loop through credential array
        for (int i = 0; i < credentialsArray.size(); i++) {
            JsonNode credential = credentialsArray.get(i);
            if (credential.get("playerId").asInt() == playerId) {
                ObjectNode updatedCredential = (ObjectNode) credential;
                if (newUsername != null && !newUsername.isBlank()) {
                    updatedCredential.put("username", newUsername);
                }
                if (newHashedPassword != null && !newHashedPassword.isBlank()) {
                    updatedCredential.put("hashedPassword", newHashedPassword);
                }
                
                // Explicitly set the updated credential back into the array
                credentialsArray.set(i, updatedCredential);
                mapper.writerWithDefaultPrettyPrinter().writeValue(file, root);
                return true;
            }
        }
        return false;
    }



    /**
     * Creates a unique player ID
     * @return the generated player ID
     */
    private int createPlayerId() {
        int candidateRange = MAX_PLAYER_ID - MIN_PLAYER_ID + 1;
        for (int attempt = 0; attempt < candidateRange * 2; attempt++) {
            int candidate = MIN_PLAYER_ID + RANDOM.nextInt(candidateRange);
            if (!playerIdExists(candidate)) {
                return candidate;
            }
        }
        for (int candidate = MIN_PLAYER_ID; candidate <= MAX_PLAYER_ID; candidate++) {
            if (!playerIdExists(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("No available player IDs in range 100-10000");
    }

    /**
     * Check if a player ID already exists
     * @param playerId the ID to be checked
     * @return true if it exists, otherwise false
     */
    private boolean playerIdExists(int playerId) {
        if (playerIdExistsInRegisteredPlayers(playerId) || playerIdExistsInAuthDatabase(playerId, platformCore.getAuthenticationDatabasePath())) {
            return true;
        }
        return playerIdExistsInPlayerDatabase(playerId, platformCore.getPlayerDatabasePath());
    }

    /**
     * Check if a player ID already exists in registered players
     * @param playerId the ID to be checked
     * @return true if it exists, otherwise false
     */
    private boolean playerIdExistsInRegisteredPlayers(int playerId) {
        for (Player player : registeredPlayers.values()) {
            if (player != null && player.getPlayerId() == playerId) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if a player ID already exists in the authorization database
     * @param playerId the ID to be checked
     * @return true if it exists, otherwise false
     */
    private boolean playerIdExistsInAuthDatabase(int playerId, String filePath) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File(filePath));
            JsonNode credentials = root.get("credentials");
            if (!(credentials instanceof ArrayNode credentialArray)) { return false; }

            // Loop through credential array
            for (JsonNode credential : credentialArray) {
                if (credential.path("playerId").asInt(Integer.MIN_VALUE) == playerId) {
                    return true;
                }
            }
        } catch (IOException ignored) {
            return false;
        }
        return false;
    }

    /**
     * Check if a player ID already exists in the player database
     * @param playerId the ID to be checked
     * @return true if it exists, otherwise false
     */
    private boolean playerIdExistsInPlayerDatabase(int playerId, String filePath) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File(filePath));
            JsonNode players = root.get("players");
            if (!(players instanceof ArrayNode playerArray)) { return false; }

            // Loop through players in database
            for (JsonNode player : playerArray) {
                if (player.path("playerId").asInt(Integer.MIN_VALUE) == playerId) {
                    return true;
                }
            }
        } catch (IOException ignored) {
            return false;
        }
        return false;
    }



    /**
     * Validates username requirements:
     * - must not be empty
     * - minimum length 4
     * - must not start with a number
     * - allowed chars: letters, digits and underscore
     * - letters are mandatory
     * @param username the username to be verified
     * @return true if valid, false otherwise
     */
    private RegistrationStatus validateUsername(String username) {
        String trimmedUsername = username == null ? "" : username.trim();
        if (trimmedUsername.length() < 4) {
            return RegistrationStatus.USERNAME_TOO_SHORT;
        }
        if (Character.isDigit(trimmedUsername.charAt(0))) {
            return RegistrationStatus.USERNAME_STARTS_WITH_NUMBER;
        }
        boolean hasLetter = false;

        // Check username conditions in relation to letters and digits
        for (int i = 0; i < trimmedUsername.length(); i++) {
            char ch = trimmedUsername.charAt(i);
            if (Character.isLetter(ch)) { hasLetter = true; continue; }
            if (Character.isDigit(ch)) { continue; }
            if (ch == '_') { continue; }
            return RegistrationStatus.USERNAME_INVALID_SYMBOL;
        }
        if (!hasLetter) { return RegistrationStatus.USERNAME_MISSING_LETTER; }
        return RegistrationStatus.SUCCESS;
    }

    /**
     * Validates password requirements:
     * - length 6-15
     * - printable ASCII 32-126
     * - at least one letter
     * - at least one number
     */
    private RegistrationStatus validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return RegistrationStatus.PASSWORD_EMPTY;
        }
        if (password.length() < 6) {
            return RegistrationStatus.PASSWORD_TOO_SHORT;
        }
        if (password.length() > 20) {
            return RegistrationStatus.PASSWORD_TOO_LONG;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;

        // Check username conditions in relation to letters and digits
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isWhitespace(ch)) { return RegistrationStatus.PASSWORD_HAS_SPACE; }
            if (Character.isLetter(ch)) { hasLetter = true; }
            if (Character.isDigit(ch)) { hasDigit = true; }
        }

        // Additional password checks
        if (!hasLetter) {
            return RegistrationStatus.PASSWORD_MISSING_LETTER;
        }
        if (!hasDigit) {
            return RegistrationStatus.PASSWORD_MISSING_NUMBER;
        }
        return RegistrationStatus.SUCCESS;
    }

    /**
     * Hashes the given password using algorithm SHA-256 and encodes it in Base64
     * @param password The plain text password to hash
     * @return A Base64-encoded SHA-256 hash of the password
     */
    public static String hashedPassword(String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        // Hash the password string as bytes and encode the hash in Base64 so it can be stored as text
        byte[] hashedBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hashedBytes);
    }

    /**
     * Compares a plaintext password with a hashed password.
     * Returns true if they match (i.e., password hasn't changed).
     */
    public boolean authenticatePasswordHash(String plainPassword, String storedHash) {
        try {
            String hashedInput = hashedPassword(plainPassword);
            return hashedInput.equals(storedHash);
        } catch (Exception e) {
            return false;
        }
    }



    /**
     * Retrieves the playerId for a given username from the auth database
     * @param username the username to look up
     * @return the playerId if found, or 0 if not found
     */
    public int getPlayerIdFromAuthDatabase(String username) {
        if (username == null || username.isBlank() || platformCore.getAuthenticationDatabasePath() == null) {
            return 0;
        }

        // Create JSON node object
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File(platformCore.getAuthenticationDatabasePath()));
            JsonNode credentials = root.get("credentials");
            if (!(credentials instanceof ArrayNode credentialArray)) { return 0; }

            // Loop through credential array
            for (JsonNode credential : credentialArray) {
                String storedUsername = credential.path("username").asText("");
                if (storedUsername.equalsIgnoreCase(username)) {
                    return credential.path("playerId").asInt(0);
                }
            }
        } catch (IOException ignored) {
            return 0;
        }
        return 0;
    }





    /**
     * Validates registration fields and returns a specific status for the first failed rule
     * @param username the username being validated
     * @param password the password being validated
     * @return new registration status
     */
    public RegistrationStatus validateRegistrationInput(String username, String password) {
        RegistrationStatus usernameStatus = validateUsername(username);
        if (usernameStatus != RegistrationStatus.SUCCESS) {
            return usernameStatus;
        }
        return validatePassword(password);
    }

    /**
     * Validates username format and returns error message for account updates
     * Uses same rules as registration validation
     * Returns null if valid, or error string if invalid
     */
    public String validateUsernameForUpdate(String username) {
        RegistrationStatus status = validateUsername(username);
        return convertStatusToErrorMessage(status);
    }

    /**
     * Validates password format and returns error message for account updates
     * Uses same rules as registration validation
     * Returns null if valid, or error string if invalid
     */
    public String validatePasswordForUpdate(String password) {
        RegistrationStatus status = validatePassword(password);
        return convertStatusToErrorMessage(status);
    }

    /**
     * Converts a RegistrationStatus enum to a user-friendly error message
     * Returns null for SUCCESS status
     */
    private String convertStatusToErrorMessage(RegistrationStatus status) {
        return switch (status) {
            case SUCCESS -> null;
            case USERNAME_TOO_SHORT -> "UsernameTooShort";
            case USERNAME_STARTS_WITH_NUMBER -> "UsernameStartsWithNumber";
            case USERNAME_INVALID_SYMBOL -> "UsernameInvalidSymbol";
            case USERNAME_MISSING_LETTER -> "UsernameMissingLetter";
            case PASSWORD_EMPTY -> "PasswordEmpty";
            case PASSWORD_TOO_SHORT -> "PasswordTooShort";
            case PASSWORD_TOO_LONG -> "PasswordTooLong";
            case PASSWORD_HAS_SPACE -> "PasswordHasSpace";
            case PASSWORD_MISSING_LETTER -> "PasswordMissingLetterOrDigit";
            case PASSWORD_MISSING_NUMBER -> "PasswordMissingLetterOrDigit";
            case USERNAME_EXISTS -> "UsernameTaken";
            case PERSISTENCE_ERROR -> "PersistenceError";
        };
    }

    /**
     * Checks if a platform session is active
     * @param sessionId the session identifier
     * @return true if session is active, otherwise false
     */
    public boolean isSessionActive(String sessionId) {
        return platformSessionManager.isSessionActive(sessionId);
    }

    /**
     * Checks whether a player is currently authenticated
     * @param player the player to check
     * @return true if the player is authenticated, false otherwise
     */
    public boolean isAuthenticated(Player player) {
        return authenticatedPlayers.contains(player);
    }

    /**
     * Checks if a username already exists (case-insensitive)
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
     * Gets the player associated with a platform session
     * @param sessionId the session identifier
     * @return Player if session exists, otherwise null
     */
    public Player getPlayerBySession(String sessionId) {
        return platformSessionManager.getPlayer(sessionId);
    }
}