package ca.ucalgary.seng300.core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.Matchmaking;
import ca.ucalgary.seng300.service.NotificationService;
import ca.ucalgary.seng300.service.PlayerDataStore;
import ca.ucalgary.seng300.service.RegistrationStatus;

/**
 * Coordinates requests between the UI and backend services.
 */
public class PlatformCore {
    private final AuthenticationService authenticationService;
    private final GameSessionManager gameSessionManager;
    private final NotificationService notificationService;
    private final PlatformSessionManager platformSessionManager;
    private final Map<String, Matchmaking> matchmakingByGame;
    private final List<String> availableGames;

    public Map<String, Player[]> ActiveGames = new HashMap<>();
    private final Map<String, String> sessionChatMessages = new HashMap<>();  // Store chat messages per session
    private final Map<String, String> globalLobbyChatMessages = new HashMap<>();  // Store global lobby chat messages

    private String authenticationDatabasePath = "src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json";
    private String playerDatabasePath = "src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json";

    /**
     * Creates a platform core with default service instances.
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
     * Creates a platform core with injected service instances.
     */
    public PlatformCore(
            AuthenticationService authenticationService,
            GameSessionManager gameSessionManager,
            NotificationService notificationService,
            PlatformSessionManager platformSessionManager
    ) {
        this.authenticationService = authenticationService;
        this.gameSessionManager = gameSessionManager;
        this.notificationService = notificationService;
        this.platformSessionManager = platformSessionManager;
        this.matchmakingByGame = new HashMap<>();
        this.availableGames = new ArrayList<>();
        this.notificationService.setSessionManager(this.platformSessionManager);
    }

    /**
     * Initializes the platform core
     */
    public void initialize() {
        this.availableGames.add("Random");
        this.availableGames.add("TicTacToe");
        this.availableGames.add("RPS");
        this.availableGames.add("Connect4");
        this.authenticationService.initialize(this.platformSessionManager);
    }

    /**
     * Returns true when a string is null or empty.
     */
    private boolean isBlank(String value) {
        if (value == null) {
            return true;
        }
        return value.isBlank();
    }

    /**
     * Converts user-facing game labels to canonical game IDs.
     */
    private String getCanonicalGameType(String gameType) {
        if (gameType == null) {
            return null;
        }

        return switch (gameType) {
            case "Rock Paper Scissors", "RockPaperScissors", "RPS" -> "RPS";
            case "ConnectFour", "Connect4" -> "Connect4";
            case "TicTacToe" -> "TicTacToe";
            default -> gameType;
        };
    }

    /**
     * Handles a game update returned by another service.
     *
     * @param event the update produced by a game session
     */
    public void dispatch(GameStateUpdate event) {
        if (event == null) return;
        switch (event.status) {
            case "MOVE_APPLIED" ->
                    notificationService.createTurnAlert(event.activePlayerId, event.sessionId);
            case "GAME_OVER" ->
                    event.recipients.forEach(id -> notifyPlayer(id, "GAME_OVER"));
            case "INVALID_MOVE" ->
                    notifyPlayer(event.activePlayerId, "INVALID_MOVE");
        }
    }

    // Return Current Info of the game (I.E Board for TicTacToe)
    public String getGameStateInfo(String sessionId) {
        if (isBlank(sessionId)) return "INVALID_SESSION";
        return gameSessionManager.GetGameStateInfo(sessionId);
    }

    // Returns PlayerID of the Current Turn Player
    public String getCurrentTurn(String sessionId) {
        if (isBlank(sessionId)) return "INVALID_SESSION";
        return gameSessionManager.GetCurrentTurn(sessionId);
    }

    // Returns Winner ID
    public String getWinnerID(String sessionId) {
        if (isBlank(sessionId)) return "INVALID_SESSION";
        return gameSessionManager.GetWinnerID(sessionId);
    }

    // Returns Player List
    public String getPlayers(String sessionId) {
        if (isBlank(sessionId)) return "INVALID_SESSION";
        return gameSessionManager.GetPlayers(sessionId);
    }

    /**
     * Gets the game type for a session
     * @param sessionId active session id
     * @return game type string
     */
    public String getGameType(String sessionId) {
        if (isBlank(sessionId)) return "";
        return gameSessionManager.getGameType(sessionId);
    }

    /**
     * Returns the current pending quit status for a player in a session
     * @param sessionId active session id
     * @param playerId player requesting status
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
     * @param sessionId active session id
     * @param playerId quitting player id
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
     * @param sessionId active session id
     * @param playerId resuming player id
     * @return true if resume succeeded
     */
    public boolean resumeQuit(String sessionId, String playerId) {
        if (isBlank(sessionId) || isBlank(playerId)) {
            return false;
        }
        return gameSessionManager.resumeQuit(sessionId, playerId);
    }

    /**
     * Finalizes a pending quit
     * @param sessionId active session id
     * @param playerId quitting player id
     * @return true if dismiss succeeded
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

    /**
     * Sends a message to one player.
     *
     * @param playerId the player to notify
     * @param msg the message to send
     */
    public void notifyPlayer(String playerId, String msg) {
        // Left minimal until UI notification wiring is implemented.
    }

    /**
     * Checks whether the given login credentials are valid.
     * If authentication succeeds but player doesn't exist in PlayerDatabase, creates the player.
     *
     * @param username the username entered by the user
     * @param password the password entered by the user
     * @return true if the login succeeds, otherwise false
     */
    public boolean authenticate(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            return false;
        }

        boolean authSuccess = authenticationService.authenticateFromAuthDatabase(username, password);
        
        if (authSuccess) {
            // Ensure player exists in PlayerDatabase
            try {
                Player existingPlayer = PlayerDataStore.findPlayerByUsername(username);
                if (existingPlayer == null) {
                    // Get playerId from AuthDatabase
                    int playerId = authenticationService.getPlayerIdFromAuthDatabase(username);
                    if (playerId > 0) {
                        Player newPlayer = new Player(playerId);
                        newPlayer.updateUsername(username);
                        PlayerDataStore.addPlayer(newPlayer);
                    }
                }
            } catch (Exception e) {
                System.err.println("[AUTH] Error ensuring player exists: " + e.getMessage());
                // Even if we fail to create the player, authentication still succeeded
                // The user can still login, they just won't have stats saved
            }
        }
        
        return authSuccess;
    }

    /**
     * Creates a new user account.
     *
     * @param username the username to register
     * @param password the password for the account
     * @return registration status describing the result
     */
    public RegistrationStatus register(String username, String password) {
        Player createdPlayer = authenticationService.register(username, password);
        if (createdPlayer == null) {
            return RegistrationStatus.PERSISTENCE_ERROR;
        }

        try {
            PlayerDataStore.addPlayer(createdPlayer);
        } catch (IOException e) {
            return RegistrationStatus.PERSISTENCE_ERROR;
        }

        return RegistrationStatus.SUCCESS;
    }

    /**
     * Updates one account field for a user.
     *
     * @param userId the user being updated
     * @param field the field to update
     * @param value the new value for the field
     * @return a simple status string describing the result
     */
    public String updateAccount(String userId, String field, String value) {
        if (isBlank(userId) || isBlank(field) || isBlank(value)) {
            return "InvalidInput";
        }

        if (!field.equals("username") && !field.equals("password")) {
            return "InvalidInput";
        }

        try {
            int playerId = Integer.parseInt(userId);
            Player player = PlayerDataStore.findPlayerByPlayerId(playerId);
            
            if (player == null) {
                return "PlayerNotFound";
            }

            if (field.equals("username")) {
                // Validate new username format using AuthenticationService
                String validationError = authenticationService.validateUsernameForUpdate(value);
                if (validationError != null) {
                    return validationError;
                }
                
                // Check if new username is same as old
                if (value.equals(player.getUsername())) {
                    return "SameAsOld";
                }
                
                // Check if new username is already taken
                if (PlayerDataStore.findPlayerByUsername(value) != null) {
                    return "UsernameTaken";
                }
                player.updateUsername(value);
                PlayerDataStore.updatePlayer(player);
                // Also update auth database by player ID
                try {
                    boolean authUpdated = authenticationService.updateCredentialInAuthDatabase(player.getPlayerId(), value, null, authenticationDatabasePath);
                    if (!authUpdated) {
                        return "AuthUpdateFailed";
                    }
                } catch (IOException e) {
                    return "AuthUpdateError";
                }
                return "Success";
            } else if (field.equals("password")) {
                // Validate new password format using AuthenticationService
                String validationError = authenticationService.validatePasswordForUpdate(value);
                if (validationError != null) {
                    return validationError;
                }
                
                // Check if new password is same as old (compare hashes)
                String currentHashedPassword = player.getPassword();
                if (authenticationService.authenticatePasswordHash(value, currentHashedPassword)) {
                    return "SameAsOld";
                }
                
                // Update password (hash it)
                String hashPass = AuthenticationService.hashedPassword(value);
                player.setPassword(hashPass);
                PlayerDataStore.updatePlayer(player);
                // Also update auth database by player ID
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
     * Places a specific player into the queue for a game type.
     *
     * @param playerId the player entering the queue
     * @param gameType the selected game type
     */
    public void joinQueue(String playerId, String gameType) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType)) {
            return;
        }

        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking == null) {
            matchmaking = new Matchmaking(canonicalGameType, this);
            matchmakingByGame.put(canonicalGameType, matchmaking);
        }
        matchmaking.resetLastMatchOutcome();

        if (isBlank(playerId)) {
            return;
        }

        try {
            int parsedPlayerId = Integer.parseInt(playerId);
            matchmaking.AddPlayerToQueue(parsedPlayerId);
        } catch (NumberFormatException ignored) {
            // Ignore malformed IDs until a typed identity/session model is finalized.
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Places a specific player into the queue for a game type.
     *
     * @param playerId the player entering the queue
     * @param gameType the selected game type
     */
    public void LeaveQueue(String playerId, String gameType) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType)) {
            return;
        }

        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking == null) {
            matchmaking = new Matchmaking(canonicalGameType, this);
            matchmakingByGame.put(canonicalGameType, matchmaking);
        }
        matchmaking.resetLastMatchOutcome();

        if (isBlank(playerId)) {
            return;
        }

        try {
            int parsedPlayerId = Integer.parseInt(playerId);
            matchmaking.RemovePlayerFromQueue(parsedPlayerId);
        } catch (NumberFormatException ignored) {
            // Ignore malformed IDs until a typed identity/session model is finalized.
        }
    }

    public String getMatchmakingLastMatchType(String gameType) {
        Matchmaking matchmaking = matchmakingByGame.get(getCanonicalGameType(gameType));
        if (matchmaking == null) {
            return "NONE";
        }
        return matchmaking.getLastMatchType();
    }

    public String getMatchmakingLastOpponentLabel(String gameType) {
        Matchmaking matchmaking = matchmakingByGame.get(getCanonicalGameType(gameType));
        if (matchmaking == null) {
            return "";
        }
        return matchmaking.getLastMatchedOpponentLabel();
    }

    public String getMatchmakingLastRoomId(String gameType) {
        Matchmaking matchmaking = matchmakingByGame.get(getCanonicalGameType(gameType));
        if (matchmaking == null) {
            return "";
        }
        return matchmaking.getLastMatchedRoomId();
    }

    public int getMatchmakingQueueSize(String gameType) {
        Matchmaking matchmaking = matchmakingByGame.get(getCanonicalGameType(gameType));
        if (matchmaking == null) {
            return 0;
        }
        return matchmaking.getQueueSize();
    }

    /**
     * Submits a move to the game session manager.
     *
     * @param sessionId the game session receiving the move
     * @param playerId the player making the move
     * @param move the move submitted by the player
     * @return the resulting game update
     */
    public GameStateUpdate submitMove(String sessionId, String playerId, String move) throws IOException {
        if (isBlank(sessionId) || isBlank(move)) {
            return null;
        }

        String resolvedPlayerId = playerId;
        if (resolvedPlayerId == null) {
            resolvedPlayerId = "";
        }

        GameStateUpdate update = gameSessionManager.submitMove(sessionId, resolvedPlayerId, move);
        if (update == null) {
            return null;
        }

        dispatch(update);
        return update;
    }

    /**
     * Returns the list of game types available in the lobby.
     *
     * @return a copy of the available game list
     */
    public List<String> requestAvailableGames() {
        return new ArrayList<>(availableGames);
    }

    /**
     * Returns the number of players currently active on the platform.
     *
     * @return the active player count
     */
    public int getActivePlayerCount() {
        // PlatformSessionManager does not expose a count yet.
        return 0;
    }

    /**
     * Checks whether a session can be opened.
     *
     * @param sessionId the session the user wants to open
     * @return a simple status string describing the result
     */
    public String openGame(String sessionId) {
        if (isBlank(sessionId)) {
            return "InvalidSession";
        }

        if (!platformSessionManager.isSessionActive(sessionId)) {
            return "InvalidSession";
        }

        return "Success";
    }

    /**
     * Starts a new game session.
     *
     * @param roomId the room used for the session
     * @param gameType the type of game to start
     */
    public void startSession(String roomId, String gameType, Player player1, Player player2) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(roomId) || isBlank(canonicalGameType)) {
            return;
        }
        // Tell LobbyUIController to Open Game Session
        Player[] ActivePlayers = {player1, player2};
        ActiveGames.put(roomId, ActivePlayers);
        gameSessionManager.startSession(roomId, canonicalGameType, player1, player2);
        System.out.println("Game session " + roomId + " started on server");
        System.out.flush();
    }

    // Returns Session ID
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
     * Ends an existing game session.
     *
     * @param sessionId the session to close
     */
    public void endSession(String sessionId) {
        if (isBlank(sessionId)) {
            return;
        }
        gameSessionManager.endSession(sessionId);
        // Remove from ActiveGames to ensure GetSessionIDByPlayer won't return stale sessions
        ActiveGames.remove(sessionId);
        // Remove chat messages when session ends
        sessionChatMessages.remove(sessionId);
    }

    /**
     * Send a chat message in a game session
     */
    public void sendChatMessage(String sessionId, int playerId, String message) {
        if (isBlank(sessionId) || isBlank(message)) {
            return;
        }
        
        Player player = null;
        try {
            player = PlayerDataStore.findPlayerByPlayerId(playerId);
        } catch (IOException e) {
            System.err.println("Error finding player for chat: " + e.getMessage());
            return;
        }
        
        if (player == null) {
            return;
        }
        
        String chatEntry = player.getUsername() + ": " + message;
        
        // Append to existing chat or create new chat log
        String existingChat = sessionChatMessages.getOrDefault(sessionId, "");
        if (existingChat.isEmpty()) {
            sessionChatMessages.put(sessionId, chatEntry);
        } else {
            sessionChatMessages.put(sessionId, existingChat + "|" + chatEntry);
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
     * Send a chat message to the global lobby
     */
    public void sendGlobalLobbyChatMessage(int playerId, String message) {

        if (isBlank(message)) {
            return;
        }
        
        Player player = null;
        try {
            player = PlayerDataStore.findPlayerByPlayerId(playerId);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        
        if (player == null) {
            return;
        }
        
        String chatEntry = player.getUsername() + ": " + message;

        // Append to existing chat or create new chat log
        String existingChat = globalLobbyChatMessages.getOrDefault("global", "");
        if (existingChat.isEmpty()) {
            globalLobbyChatMessages.put("global", chatEntry);
        } else {
            globalLobbyChatMessages.put("global", existingChat + "|" + chatEntry);
        }
    }

    /**
     * Get all global lobby chat messages
     */
    public String getGlobalLobbyChatMessages() {
        String result = globalLobbyChatMessages.getOrDefault("global", "");
        return result;
    }



    // File path getter/setter methods
    // Used across classes to access and modify database files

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

    //ALEX'S ADDITION (for testing)
    public AuthenticationService getAuthenticationService() {
        return authenticationService;
    }
}