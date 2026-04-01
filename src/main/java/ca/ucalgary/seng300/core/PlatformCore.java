package ca.ucalgary.seng300.core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.GameEngine;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.Matchmaking;
import ca.ucalgary.seng300.service.NotificationService;
import ca.ucalgary.seng300.service.PlayerDataStore;
import ca.ucalgary.seng300.service.RegistrationStatus;

/**
 * Coordinates requests between the UI and backend services.
 */
public class PlatformCore {
    // Listener for remote join events
    public interface RemoteJoinListener {
        void onRemotePlayerJoined(String roomId, String gameType);
    }

    private RemoteJoinListener remoteJoinListener;

    public void setRemoteJoinListener(RemoteJoinListener listener) {
        this.remoteJoinListener = listener;
    }

    public void notifyRemoteJoin(String roomId, String gameType) {
        // Connect host as client to localhost if not already connected, using the same roomId.
        // Only notify UI after this succeeds.
        String canonicalGameType = getCanonicalGameType(gameType);
        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        boolean hostConnected = true;
        if (matchmaking != null && !matchmaking.isConnectedToRemote()) {
            try {
                String playerLabel = "Host";
                hostConnected = matchmaking.joinRemoteGameWithRoomId("127.0.0.1", 9999, roomId);
            } catch (IOException e) {
                System.err.println("[PlatformCore] Host failed to connect as client after remote join: " + e.getMessage());
                hostConnected = false;
            }
        }

        if (hostConnected && remoteJoinListener != null) {
            remoteJoinListener.onRemotePlayerJoined(roomId, gameType);
        }
    }

    private static final String AUTH_DATABASE_PATH = "src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json";

    private final AuthenticationService authenticationService;
    private final GameSessionManager gameSessionManager;
    private final NotificationService notificationService;
    private final PlatformSessionManager platformSessionManager;
    private final Map<String, Matchmaking> matchmakingByGame;
    private final List<String> availableGames;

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
        initializeAvailableGames();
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
        initializeAvailableGames();
        this.notificationService.setSessionManager(this.platformSessionManager);
    }

    /**
     * Adds the game types that can be shown in the lobby.
     */
    private void initializeAvailableGames() {
        this.availableGames.add("Random");
        this.availableGames.add("TicTacToe");
        this.availableGames.add("RPS");
        this.availableGames.add("Connect4");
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
        if (event == null) {
            return;
        }
        switch (event.status) {
            case "MOVE_APPLIED" ->
                notificationService.createTurnAlert(event.activePlayerId, event.sessionId);
            case "GAME_OVER" ->
                event.recipients.forEach(id -> notifyPlayer(id, "GAME_OVER"));
            case "INVALID_MOVE" ->
                notifyPlayer(event.activePlayerId, "INVALID_MOVE");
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
     *
    * @param username the username entered by the user
     * @param password the password entered by the user
     * @return true if the login succeeds, otherwise false
     */
    public boolean authenticate(String username, String password) {
        if (isBlank(username) || isBlank(password) || username.equals("AI")) {
            return false;
        }

        return authenticationService.authenticateFromAuthDatabase(username, password, AUTH_DATABASE_PATH);
    }

    /**
     * Creates a new user account.
     *
     * @param username the username to register
     * @param password the password for the account
     * @return registration status describing the result
     */
    public RegistrationStatus register(String username, String password) {
        RegistrationStatus validationStatus = authenticationService.validateRegistrationInput(username, password);
        if (validationStatus != RegistrationStatus.SUCCESS) {
            return validationStatus;
        }

        String trimmedUsername = username.trim();

        try {
            Player existing = PlayerDataStore.findPlayerByUsername(trimmedUsername);
            if (existing != null) {
                return RegistrationStatus.USERNAME_EXISTS;
            }
        } catch (IOException e) {
            return RegistrationStatus.PERSISTENCE_ERROR;
        }

        if (authenticationService.credentialExistsInAuthDatabase(trimmedUsername, AUTH_DATABASE_PATH)) {
            return RegistrationStatus.USERNAME_EXISTS;
        }

        Player createdPlayer = authenticationService.register(trimmedUsername, password);
        if (createdPlayer == null) {
            return RegistrationStatus.PERSISTENCE_ERROR;
        }

        try {
            PlayerDataStore.addPlayer(createdPlayer);
            boolean savedCredential = authenticationService.addCredentialToAuthDatabase(
                    createdPlayer.getPlayerId(),
                    createdPlayer.getUsername(),
                    password,
                    AUTH_DATABASE_PATH
            );
            if (!savedCredential) {
                return RegistrationStatus.PERSISTENCE_ERROR;
            }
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

        return "NotImplemented";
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
            matchmaking.AddPlayerToQueue(playerId);
        } catch (IOException e) {
            throw new RuntimeException(e);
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
     * Submits a move when the caller does not provide a player id.
     *
     * @param sessionId the game session receiving the move
     * @param move the move submitted by the player
     */
    public void submitMove(String sessionId, String move) throws IOException {
        submitMove(sessionId, "", move);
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


        gameSessionManager.startSession(roomId, canonicalGameType, player1, player2);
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
    }



    // Retrieve game session states
    public Object getSessionState(String sessionId) { return gameSessionManager.getSessionStates().get(sessionId); }

    // Retrieve game session engines
    public GameEngine getSessionEngine(String sessionId) { return gameSessionManager.getSessionEngines().get(sessionId); }

    // Retrieve game session players
    public Player[] getSessionPlayers(String sessionId) { return gameSessionManager.getSessionPlayers().get(sessionId); }


    // ===== NETWORKING/REMOTE GAME SUPPORT =====

    /**
     * Host a multiplayer game on the local network.
     * Starts a server listening for remote players to connect.
     * 
     * @param gameType the game type to host
     */
    public void hostMultiplayerGame(String gameType) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType)) {
            return;
        }

        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking == null) {
            matchmaking = new Matchmaking(canonicalGameType, this);
            matchmakingByGame.put(canonicalGameType, matchmaking);
        }

        matchmaking.startAsServer();
        // Do NOT connect as client here!
    }

    // When a remote player joins, connect the host as a client to localhost

    /**
     * Stop hosting a multiplayer game.
     * 
     * @param gameType the game type being hosted
     */
    public void stopHostingGame(String gameType) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType)) {
            return;
        }

        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking != null) {
            matchmaking.stopServer();
        }
    }

    /**
     * Join a multiplayer game hosted on the remote network.
     * Connects to the specified server as a client.
     * 
     * @param gameType the game type to join
     * @param serverAddress the IP address of the hosting player
     * @param serverPort the port the host is listening on
     * @param playerId the local player ID
     * @return true if connection successful, false otherwise
     */
    public boolean joinMultiplayerGame(String gameType, String serverAddress, int serverPort, String playerId) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType)) {
            return false;
        }

        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking == null) {
            matchmaking = new Matchmaking(canonicalGameType, this);
            matchmakingByGame.put(canonicalGameType, matchmaking);
        }

        try {
            return matchmaking.joinRemoteGame(serverAddress, serverPort, playerId);
        } catch (IOException e) {
            System.err.println("[PlatformCore] Error joining remote game: " + e.getMessage());
            return false;
        }
    }

    /**
     * Disconnect from a remote multiplayer game.
     * 
     * @param gameType the game type
     */
    public void disconnectFromRemoteGame(String gameType) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType)) {
            return;
        }

        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking != null) {
            matchmaking.disconnectRemoteGame();
        }
    }

    /**
     * Get the networking client for a game type (used by game controllers).
     * 
     * @param gameType the game type
     * @return the NetworkingClient instance or null if not connected
     */
    public ca.ucalgary.seng300.service.network.NetworkingClient getNetworkingClient(String gameType) {
        String canonicalGameType = getCanonicalGameType(gameType);
        if (isBlank(canonicalGameType)) {
            return null;
        }

        Matchmaking matchmaking = matchmakingByGame.get(canonicalGameType);
        if (matchmaking != null) {
            return matchmaking.getNetworkingClient();
        } else {
            return null;
        }
    }
}