package ca.ucalgary.seng300.core;

import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.Matchmaking;
import ca.ucalgary.seng300.service.NotificationService;
import ca.ucalgary.seng300.service.PlayerDataStore;
import ca.ucalgary.seng300.service.RegistrationStatus;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Primary platform core structure to handle sessions, games, notifications, etc.
 * Initialized in ServerApp and acts as the backend communication network
 * @version 1.4
 */

public class PlatformCore {
    private final AuthenticationService authenticationService;
    private final GameSessionManager gameSessionManager;
    private final NotificationService notificationService;
    private final PlatformSessionManager platformSessionManager;
    private final Map<String, Matchmaking> matchmakingByGame;
    private final List<String> availableGames;
    private final Map<String, String> sessionChatMessages = new HashMap<>();
    private final Map<String, String> globalLobbyChatMessages = new HashMap<>();
    public Map<String, Player[]> ActiveGames = new HashMap<>();
    private String authenticationDatabasePath = "src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json";
    private String playerDatabasePath = "src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json";

    /**
     * Constructor for platform core
     * Creates a platform core with default service instances
     */
    public PlatformCore() {
        this.authenticationService = new AuthenticationService();
        this.gameSessionManager = new GameSessionManager();
        this.notificationService = new NotificationService();
        this.platformSessionManager = new PlatformSessionManager();
        this.matchmakingByGame = new HashMap<>();
        this.availableGames = new ArrayList<>();
        this.notificationService.setSessionManager(this.platformSessionManager);
    }

    /**
     * Initializes the platform core services
     */
    public void initialize() {
        this.availableGames.add("Random");
        this.availableGames.add("TicTacToe");
        this.availableGames.add("RPS");
        this.availableGames.add("Connect4");
        this.authenticationService.initialize(this.platformSessionManager);
    }

    /**
     * Creates a new user account
     * @param username the username to register
     * @param password the password for the account
     * @return registration status describing the result
     */
    public RegistrationStatus register(String username, String password) {
        Player createdPlayer = authenticationService.register(username, password);
        if (createdPlayer == null) {
            return RegistrationStatus.PERSISTENCE_ERROR;
        }

        // Add new player to the database
        try {
            PlayerDataStore.addPlayer(createdPlayer);
        } catch (IOException e) {
            return RegistrationStatus.PERSISTENCE_ERROR;
        }
        return RegistrationStatus.SUCCESS;
    }

    /**
     * If authentication succeeds and player doesn't exist in PlayerDatabase, create the player
     * @param username the username entered by the user
     * @param password the password entered by the user
     * @return true if the login succeeds, otherwise false
     */
    public boolean authenticate(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            return false;
        }
        boolean authSuccess = authenticationService.authenticateFromAuthDatabase(username, password);

        // Authenticate the user logging in
        if (authSuccess) {
            try {
                Player existingPlayer = PlayerDataStore.findPlayerByUsername(username);
                if (existingPlayer == null) {
                    int playerId = authenticationService.getPlayerIdFromAuthDatabase(username);
                    if (playerId > 0) {
                        Player newPlayer = new Player(playerId);
                        newPlayer.updateUsername(username);
                        PlayerDataStore.addPlayer(newPlayer);
                    }
                }
            } catch (Exception e) {
                System.err.println("[AUTH] Error ensuring player exists: " + e.getMessage());
            }
        }
        return authSuccess;
    }

    /**
     * Updates a specified account field for a user
     * @param userId the user being updated
     * @param field the field to update
     * @param value the new value for the field
     * @return a simple status string describing the result
     */
    public String updateAccount(String userId, String field, String value) {
        if (isBlank(userId) || isBlank(field) || isBlank(value) || (!field.equals("username") && !field.equals("password"))) {
            return "InvalidInput";
        }

        // Update the player account attribute
        try {
            int playerId = Integer.parseInt(userId);
            Player player = PlayerDataStore.findPlayerByPlayerId(playerId);
            if (player == null) { return "PlayerNotFound"; }

            // Update username
            if (field.equals("username")) {
                String validationError = authenticationService.validateUsernameForUpdate(value);
                if (validationError != null) { return validationError; }
                if (value.equals(player.getUsername())) { return "SameAsOld"; }
                if (PlayerDataStore.findPlayerByUsername(value) != null) { return "UsernameTaken"; }

                // Finalize account setting changes
                player.updateUsername(value);
                PlayerDataStore.updatePlayer(player);
                try {
                    boolean authUpdated = authenticationService.updateCredentialInAuthDatabase(player.getPlayerId(), value, null, authenticationDatabasePath);
                    if (!authUpdated) {
                        return "AuthUpdateFailed";
                    }
                } catch (IOException e) {
                    return "AuthUpdateError";
                }
                return "Success";
            }

            // Update password
            if (field.equals("password")) {
                String validationError = authenticationService.validatePasswordForUpdate(value);
                if (validationError != null) { return validationError; }
                
                // Check if new password is same as old (compare hashes)
                String currentHashedPassword = player.getPassword();
                if (authenticationService.authenticatePasswordHash(value, currentHashedPassword)) { return "SameAsOld"; }

                // Finalize account setting changes (hash password)
                String hashPass = AuthenticationService.hashedPassword(value);
                player.updatePassword(hashPass);
                PlayerDataStore.updatePlayer(player);
                try {
                    boolean authUpdated = authenticationService.updateCredentialInAuthDatabase(player.getPlayerId(), null, hashPass, authenticationDatabasePath);
                    if (!authUpdated) {
                        return "AuthUpdateFailed";
                    }
                } catch (IOException e) {
                    return "AuthUpdateError";
                }
                return "Success";
            }
        } catch (NumberFormatException e) {
            return "InvalidInput";
        } catch (Exception e) {
            return "Error";
        }
        return "Error";
    }



    /**
     * Places a specific player into the queue for a game type
     * @param playerId the player entering the queue
     * @param gameType the selected game type
     */
    public void joinQueue(String playerId, String gameType) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType) || isBlank(playerId)) {
            return;
        }

        // Initialize matchmaking system for each game type
        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking == null) {
            matchmaking = new Matchmaking(canonicalGameType, this);
            matchmakingByGame.put(canonicalGameType, matchmaking);
        }
        matchmaking.resetLastMatchOutcome();

        // Add player to matchmaking queue
        try {
            int parsedPlayerId = Integer.parseInt(playerId);
            matchmaking.AddPlayerToQueue(parsedPlayerId);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (NumberFormatException ignored) { }
    }

    /**
     * Places a specific player into the queue for a game type
     * @param playerId the player entering the queue
     * @param gameType the selected game type
     */
    public void LeaveQueue(String playerId, String gameType) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType) || isBlank(playerId)) {
            return;
        }

        // Initialize matchmaking system for each game type
        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking == null) {
            matchmaking = new Matchmaking(canonicalGameType, this);
            matchmakingByGame.put(canonicalGameType, matchmaking);
        }
        matchmaking.resetLastMatchOutcome();

        // Add player to matchmaking queue
        try {
            int parsedPlayerId = Integer.parseInt(playerId);
            matchmaking.RemovePlayerFromQueue(parsedPlayerId);
        } catch (NumberFormatException ignored) { }
    }

    /**
     * Get the most recent match type via matchmaking
     * @param gameType the current game being played
     * @return the match type
     */
    public String getMatchmakingLastMatchType(String gameType) {
        Matchmaking matchmaking = matchmakingByGame.get(getCanonicalGameType(gameType));
        if (matchmaking == null) {
            return "NONE";
        }
        return matchmaking.getLastMatchType();
    }

    /**
     * Get the recent opponent label via matchmaking
     * @param gameType the current game being played
     * @return the opponent label
     */
    public String getMatchmakingLastOpponentLabel(String gameType) {
        Matchmaking matchmaking = matchmakingByGame.get(getCanonicalGameType(gameType));
        if (matchmaking == null) {
            return "";
        }
        return matchmaking.getLastMatchedOpponentLabel();
    }

    /**
     * Get the most recent session ID via matchmaking
     * @param gameType the current game being played
     * @return the session ID
     */
    public String getMatchmakingLastRoomId(String gameType) {
        Matchmaking matchmaking = matchmakingByGame.get(getCanonicalGameType(gameType));
        if (matchmaking == null) {
            return "";
        }
        return matchmaking.getLastMatchedRoomId();
    }

    /**
     * Get the number of players currently in queue
     * @param gameType the current game being played
     * @return the number of players
     */
    public int getMatchmakingQueueSize(String gameType) {
        Matchmaking matchmaking = matchmakingByGame.get(getCanonicalGameType(gameType));
        if (matchmaking == null) {
            return 0;
        }
        return matchmaking.getQueueSize();
    }



    /**
     * Submits a move to the game session manager
     * @param sessionId the game session receiving the move
     * @param playerId the player making the move
     * @param move the move submitted by the player
     * @return the resulting game update
     */
    public GameStateUpdate submitMove(String sessionId, String playerId, String move) throws IOException {
        if (isBlank(sessionId) || isBlank(move)) { return null; }
        if (playerId == null) { playerId = ""; }

        // Submit the move via game session manager
        GameStateUpdate update = gameSessionManager.submitMove(sessionId, playerId, move); if (update == null) { return null; }
        return update;
    }

    /**
     * Starts a new game session
     * @param roomId the room used for the session
     * @param gameType the type of game to start
     */
    public void startSession(String roomId, String gameType, Player player1, Player player2) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(roomId) || isBlank(canonicalGameType)) { return; }

        // Tell LobbyUIController to open game session
        Player[] ActivePlayers = {player1, player2};
        ActiveGames.put(roomId, ActivePlayers);
        gameSessionManager.startSession(roomId, canonicalGameType, player1, player2);
        System.out.println("Game session " + roomId + " started on server");
        System.out.flush();
    }

    /**
     * Ends an existing game session
     * @param sessionId the session to close
     */
    public void endSession(String sessionId) {
        if (!isBlank(sessionId)) {
            gameSessionManager.endSession(sessionId);
            ActiveGames.remove(sessionId);
            sessionChatMessages.remove(sessionId);
        }
    }

    /**
     * Ends an existing game session
     * @param PlayerID the session to close
     */
    public String GetSessionIDByPlayer(int PlayerID) {
        for (Map.Entry<String, Player[]> entry: ActiveGames.entrySet()) {
            for (Player player : entry.getValue()) {
                if (player.getPlayerId() == PlayerID) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }



    /**
     * Send a chat message in a game session
     * @param playerId the player ID
     * @param message the string message being sent
     */
    public void sendChatMessage(String sessionId, int playerId, String message) {
        if (!isBlank(sessionId) && !isBlank(message)) {
            Player player;
            try {
                player = PlayerDataStore.findPlayerByPlayerId(playerId); if (player == null) { return; }
            } catch (IOException e) {
                System.err.println("Error finding player for chat: " + e.getMessage());
                return;
            }
            String chatEntry = player.getUsername() + ": " + message;
            String existingChat = sessionChatMessages.getOrDefault(sessionId, "");

            // Append to existing chat or create new chat log
            if (existingChat.isEmpty()) {
                sessionChatMessages.put(sessionId, chatEntry);
            } else {
                sessionChatMessages.put(sessionId, existingChat + "|" + chatEntry);
            }
        }
    }

    /**
     * Send a chat message to the global lobby
     * @param playerId the player ID
     * @param message the string message being sent
     */
    public void sendGlobalLobbyChatMessage(int playerId, String message) {
        if (!isBlank(message)) {
            Player player;
            try {
                player = PlayerDataStore.findPlayerByPlayerId(playerId); if (player == null) { return; }
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
            String chatEntry = player.getUsername() + ": " + message;
            String existingChat = globalLobbyChatMessages.getOrDefault("global", "");

            // Append to existing chat or create new chat log
            if (existingChat.isEmpty()) {
                globalLobbyChatMessages.put("global", chatEntry);
            } else {
                globalLobbyChatMessages.put("global", existingChat + "|" + chatEntry);
            }
        }
    }

    /**
     * Get all chat messages from a session
     */
    public String getChatMessages(String sessionId) {
        if (isBlank(sessionId)) {
            return "";
        }
        return sessionChatMessages.getOrDefault(sessionId, "");
    }

    /**
     * Get all global lobby chat messages
     */
    public String getGlobalLobbyChatMessages() {
        String result = globalLobbyChatMessages.getOrDefault("global", "");
        return result;
    }



    /**
     * Get the authentication database file path attribute
     * @return the database file path
     */
    public String getAuthenticationDatabasePath() {
        return this.authenticationDatabasePath;
    }

    /**
     * Get the general player database file path attribute
     * @return the database file path
     */
    public String getPlayerDatabasePath() {
        return this.playerDatabasePath;
    }

    /**
     * Update the authentication database file path
     * @param newPath the new path that represents the database location
     */
    public void setAuthenticationDatabasePath(String newPath) {
        if (newPath != null && !newPath.isEmpty()) {
            this.authenticationDatabasePath = newPath;
        }
    }

    /**
     * Update the player database file path
     * @param newPath the new path that represents the database location
     */
    public void setPlayerDatabasePath(String newPath) {
        if (newPath != null && !newPath.isEmpty()) {
            this.playerDatabasePath = newPath;
        }
    }



    /**
     * Checks if a string is null or blank
     * @param value the string value to be checked
     * @return true if blank, otherwise false
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Retrieve authentication services for current platform core
     * @return authentication services instance
     */
    public AuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    /**
     * Return string format of game state
     * @param sessionId the current session ID
     * @return string conversion
     */
    public String getGameStateInfo(String sessionId) {
        if (isBlank(sessionId)) return "INVALID_SESSION";
        return gameSessionManager.GetGameStateInfo(sessionId);
    }

    /**
     * Return player ID of the current player (current turn)
     * @param sessionId the current session ID
     * @return string conversion
     */
    public String getCurrentTurn(String sessionId) {
        if (isBlank(sessionId)) return "INVALID_SESSION";
        return gameSessionManager.GetCurrentTurn(sessionId);
    }

    /**
     * Return the winner of a specific session
     * @param sessionId the current session ID
     * @return string conversion
     */
    public String getWinnerID(String sessionId) {
        if (isBlank(sessionId)) return "INVALID_SESSION";
        return gameSessionManager.GetWinnerID(sessionId);
    }

    /**
     * Return the list of players associated with a game session
     * @param sessionId the current session ID
     * @return string conversion
     */
    public String getPlayers(String sessionId) {
        if (isBlank(sessionId)) return "INVALID_SESSION";
        return gameSessionManager.GetPlayers(sessionId);
    }

    /**
     * Gets the game type for a given session
     * @param sessionId the current session ID
     * @return string conversion
     */
    public String getGameType(String sessionId) {
        if (isBlank(sessionId)) return "";
        return gameSessionManager.getGameType(sessionId);
    }

    /**
     * Converts gameType string into universal representation
     * @param gameType the original game type string to be converted
     * @return a shorted/universal version, otherwise itself
     */
    private String getCanonicalGameType(String gameType) {
        return switch (gameType) {
            case "Rock Paper Scissors", "RockPaperScissors", "RPS" -> "RPS";
            case "ConnectFour", "Connect4" -> "Connect4";
            case "TicTacToe" -> "TicTacToe";
            default -> gameType;
        };
    }



    /**
     * Returns the current pending quit status for a player in a session
     * @param sessionId active session ID
     * @param playerId quitting player ID
     * @return quit status string
     */
    public String getQuitStatus(String sessionId, String playerId) {
        if (isBlank(sessionId) || isBlank(playerId)) {
            return "NONE";
        }
        return gameSessionManager.getQuitStatus(sessionId, playerId);
    }

    /**
     * Marks a session as pending quit for the given player
     * @param sessionId active session ID
     * @param playerId quitting player ID
     * @return true if request accepted
     */
    public boolean requestQuit(String sessionId, String playerId) {
        if (isBlank(sessionId) || isBlank(playerId)) {
            return false;
        }
        return gameSessionManager.requestQuit(sessionId, playerId);
    }

    /**
     * Resumes a session previously marked as pending quit
     * @param sessionId active session ID
     * @param playerId resuming player ID
     * @return true if resume succeeded
     */
    public boolean resumeQuit(String sessionId, String playerId) {
        if (isBlank(sessionId) || isBlank(playerId)) {
            return false;
        }
        return gameSessionManager.resumeQuit(sessionId, playerId);
    }

    /**
     * Finalizes a pending quit request
     * @param sessionId active session ID
     * @param playerId quitting player ID
     * @return true if dismiss succeeded, otherwise false
     */
    public boolean dismissQuit(String sessionId, String playerId) {
        if (isBlank(sessionId) || isBlank(playerId)) {
            return false;
        }
        try {
            return gameSessionManager.dismissQuit(sessionId, playerId);
        } catch (IOException e) {
            return false;
        }
    }
}