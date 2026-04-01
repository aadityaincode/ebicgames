package ca.ucalgary.seng300.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.network.NetworkingClient;
import ca.ucalgary.seng300.service.network.NetworkingServer;

/**
     * Matchmaking Service that queues players based on the specific game type.
     * @author Denis Torjai
     * @version 1.0
     */

public class Matchmaking {
    public static final String MATCH_TYPE_REAL_PLAYER = "REAL_PLAYER";
    public static final String MATCH_TYPE_TIMEOUT_LOCAL = "TIMEOUT_LOCAL";

    private static final long SOLO_TIMEOUT_MS = 3_000;
    private static final long MATCHMAKING_TICK_MS = 250;

    // Matchmaking Service

    // Variables
    private static final String RANDOM_CHARACTERS = "1234567890abcdefghijklmnopqrstuvwxyz";
    public String Game;
    private final Thread enqueueThread;
    private final PlatformCore Core;
    private final Object queueLock = new Object();
    private volatile String lastMatchType = "NONE";
    private volatile String lastMatchedRoomId = "";
    private volatile String lastMatchedOpponentLabel = "";

    /** Initialized Matchmaking class
     * @param gameType the game that will be played
     */

    // Initiates a matchmaking class for a game
    public Matchmaking(String gameType, PlatformCore Core ) {
        this.Game = gameType;
        this.Core = Core;
        // Create a Thread and Call Matchmaking Function
        enqueueThread = Thread.startVirtualThread(() -> {
            try {
                matchmaking();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private String GenerateString() {
        Random random = new Random();

        // Generate Random String
        StringBuilder RoomID = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            // Get a random character, and append into RoomID
            int character = random.nextInt(RANDOM_CHARACTERS.length());
            RoomID.append(RANDOM_CHARACTERS.charAt(character));
        }

        return RoomID.toString();
    }

    private void matchmaking() throws IOException {
        // Loop while the Thread exists
        while (!Thread.currentThread().isInterrupted()) {
            attemptMatch();
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(MATCHMAKING_TICK_MS));
        }
    }

    private void attemptMatch() throws IOException {
        String roomId = null;
        String matchType = null;
        String opponentLabel = null;

        synchronized (queueLock) {
            if (QueueingPlayers.size() >= 2) {
                Iterator<String> playerIds = QueueingPlayers.keySet().iterator();
                String playerOne = playerIds.next();
                String playerTwo = playerIds.next();

                QueueingPlayers.remove(playerOne);
                QueueingPlayers.remove(playerTwo);
                enqueueTimes.remove(playerOne);
                enqueueTimes.remove(playerTwo);

                roomId = "pvp-" + GenerateString();
                matchType = MATCH_TYPE_REAL_PLAYER;
                opponentLabel = "REAL_PLAYER_JOINED";

                // Set up match with player
                Player player1 = PlayerDataStore.findPlayerByPlayerId(playerOne);
                Player player2 = PlayerDataStore.findPlayerByPlayerId(playerTwo);
                Core.startSession(roomId, Game, player1, player2);
            } else if (QueueingPlayers.size() == 1) {
                String waitingPlayerId = QueueingPlayers.keySet().iterator().next();
                Long enqueuedAt = enqueueTimes.get(waitingPlayerId);
                if (enqueuedAt != null && (System.currentTimeMillis() - enqueuedAt) >= SOLO_TIMEOUT_MS) {
                    QueueingPlayers.remove(waitingPlayerId);
                    enqueueTimes.remove(waitingPlayerId);

                    roomId = "solo-" + GenerateString();
                    matchType = MATCH_TYPE_TIMEOUT_LOCAL;
                    opponentLabel = "LOCAL_SYSTEM_TIMEOUT";

                    // Set up match against AI player (legacy fallback: use int 0 for AI)
                    Player player1 = PlayerDataStore.findPlayerByPlayerId(waitingPlayerId);
                    Player player2 = new Player("AI");
                    Core.startSession(roomId, Game, player1, player2);
                }
            }
        }
        if (roomId != null) {
            lastMatchType = matchType;
            lastMatchedRoomId = roomId;
            lastMatchedOpponentLabel = opponentLabel;
            System.out.printf(
                    "[Matchmaking] game=%s status=%s roomId=%s opponent=%s timeoutSeconds=%d%n",
                    Game,
                    matchType,
                    roomId,
                    opponentLabel,
                        Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL.equals(matchType) ? 3 : 0
            );
        }
    }

    // Current Players Queueing
    HashMap<String, Player> QueueingPlayers = new HashMap<>();
    private final Map<String, Long> enqueueTimes = new HashMap<>();

    /**
     * Adds players to queue
     */

    // Adds a Player to the Queue
    public void AddPlayerToQueue(String playerIdStr) throws IOException {
        // Retrieve Player Object by playerIdStr
        if (PlayerDataStore.playerExists(playerIdStr)){
            Player player = PlayerDataStore.findPlayerByPlayerId(playerIdStr);
            synchronized (queueLock) {
                if (!QueueingPlayers.containsKey(player.getPlayerId())) {
                    QueueingPlayers.put(player.getPlayerId(), player);
                    enqueueTimes.put(player.getPlayerId(), System.currentTimeMillis());
                }
            }
        } else {
            throw new IllegalStateException("Player " + playerIdStr + " does not exist");
        }
    }

    // Kill Thread
    public void stop() {
        enqueueThread.interrupt();
    }

    public void resetLastMatchOutcome() {
        lastMatchType = "NONE";
        lastMatchedRoomId = "";
        lastMatchedOpponentLabel = "";
    }

    public String getLastMatchType() {
        return lastMatchType;
    }

    public String getLastMatchedRoomId() {
        return lastMatchedRoomId;
    }

    public String getLastMatchedOpponentLabel() {
        return lastMatchedOpponentLabel;
    }

    public int getQueueSize() {
        synchronized (queueLock) {
            return QueueingPlayers.size();
        }
    }

    // ===== REMOTE NETWORKING SUPPORT =====

    private NetworkingServer networkingServer;
    private NetworkingClient networkingClient;
    private int remoteServerPort = 9999;

    /**
     * Start the app as a server to host a game.
     * Call this when user clicks "Host Game" button.
     */
    public void startAsServer() {
        if (networkingServer == null) {
            networkingServer = new NetworkingServer(remoteServerPort);
            networkingServer.start();
            System.out.println("[Matchmaking] Started server on port " + remoteServerPort);
        }
    }

    /**
     * Stop the server when done hosting.
     */
    public void stopServer() {
        if (networkingServer != null) {
            networkingServer.stop();
            networkingServer = null;
            System.out.println("[Matchmaking] Server stopped");
        }
    }

    /**
     * Join a remote game by connecting to the specified server.
     */
    public boolean joinRemoteGame(String serverAddress, int serverPort, String playerLabel) throws IOException {
        this.remoteServerPort = serverPort;

        networkingClient = new NetworkingClient(serverAddress, serverPort);
        if (networkingClient.connect()) {
            System.out.println("[Matchmaking] Connected to remote server at " + serverAddress + ":" + serverPort);
            // Register to room after connecting
            String roomId = "remote-room-" + System.currentTimeMillis();
            String opponentId = "host";
            String opponentLabel = "Host";
            networkingClient.registerToRoom(roomId, opponentId, opponentLabel, this.Game);
            return true;
        } else {
            System.err.println("[Matchmaking] Failed to connect to remote server");
            return false;
        }
    }

    /**
     * Join a remote game by connecting to the specified server, specifying the roomId.
     * Used for host to join the same room as the remote client.
     */
    public boolean joinRemoteGameWithRoomId(String serverAddress, int serverPort, String roomId) throws IOException {
        this.remoteServerPort = serverPort;

        networkingClient = new NetworkingClient(serverAddress, serverPort);
        if (networkingClient.connect()) {
            System.out.println("[Matchmaking] Host connected to own server at " + serverAddress + ":" + serverPort);
            // Register to the same room as the remote client
            String opponentId = "remote";
            String opponentLabel = "RemotePlayer";
            networkingClient.registerToRoom(roomId, opponentId, opponentLabel, this.Game);
            return true;
        } else {
            System.err.println("[Matchmaking] Host failed to connect to own server");
            return false;
        }
    }

    /**
     * Disconnect from remote game.
     */
    public void disconnectRemoteGame() {
        if (networkingClient != null) {
            networkingClient.disconnect();
            networkingClient = null;
            System.out.println("[Matchmaking] Disconnected from remote game");
        }
    }

    /**
     * Check if currently connected to a remote server.
     */
    public boolean isConnectedToRemote() {
        return networkingClient != null && networkingClient.isConnected();
    }

    /**
     * Get the current networking client instance.
     */
    public NetworkingClient getNetworkingClient() {
        return networkingClient;
    }

}

