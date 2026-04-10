package ca.ucalgary.seng300.service;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

/**
 * Matchmaking Service that queues players based on the specific game type
 * Places players in queue to be matched with another player
 * @version 1.2
 */

public class Matchmaking {
    public static final String MATCH_TYPE_REAL_PLAYER = "REAL_PLAYER";
    public static final String MATCH_TYPE_TIMEOUT_LOCAL = "TIMEOUT_LOCAL";
    private static final long SOLO_TIMEOUT_MS = 3_000;
    private static final long MATCHMAKING_TICK_MS = 250;

    // Additional variables
    private static final String RANDOM_CHARACTERS = "1234567890abcdefghijklmnopqrstuvwxyz";
    public String Game;
    private final Thread enqueueThread;
    private final PlatformCore Core;
    private final Object queueLock = new Object();
    private volatile String lastMatchType = "NONE";
    private volatile String lastMatchedRoomId = "";
    private volatile String lastMatchedOpponentLabel = "";
    private final HashMap<Integer, Player> QueueingPlayers = new HashMap<>();
    private final Map<Integer, Long> enqueueTimes = new HashMap<>();

    /**
     * Matchmaking class constructor
     * @param gameType the type of game for matchmaking
     * @param Core the primary platform core instance
     */
    public Matchmaking(String gameType, PlatformCore Core ) {
        this.Game = gameType;
        this.Core = Core;

        // Create a thread and call matchmaking function
        enqueueThread = Thread.startVirtualThread(() -> {
            try {
                matchmaking();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Primary loop for matchmaking functionality
     * Continuously checks for players to be matched in queue
     */
    private void matchmaking() throws IOException {
        while (!Thread.currentThread().isInterrupted()) {
            attemptMatch();
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(MATCHMAKING_TICK_MS));
        }
    }

    /**
     * Generated a string to represent a session ID
     * @return a new session ID string
     */
    private String GenerateString() {
        StringBuilder sessionID = new StringBuilder();
        Random random = new Random();

        // Get a random character, and append into session ID
        for (int i = 0; i < 5; i++) {
            int character = random.nextInt(RANDOM_CHARACTERS.length());
            sessionID.append(RANDOM_CHARACTERS.charAt(character));
        }
        return sessionID.toString();
    }



    /**
     * Attempts a match between two given players
     * Primary method for starting a session and updating queues
     */
    private void attemptMatch() throws IOException {
        String roomId = null;
        String matchType = null;
        String opponentLabel = null;

        // Check queue size and give appropriate matchmaking
        synchronized (queueLock) {
            if (QueueingPlayers.size() >= 2) {
                Iterator<Integer> playerIds = QueueingPlayers.keySet().iterator();
                Integer playerOne = playerIds.next();
                Integer playerTwo = playerIds.next();

                // Remove players from queue and generate session ID
                QueueingPlayers.remove(playerOne);
                QueueingPlayers.remove(playerTwo);
                enqueueTimes.remove(playerOne);
                enqueueTimes.remove(playerTwo);
                roomId = GenerateString();
                matchType = MATCH_TYPE_REAL_PLAYER;
                opponentLabel = "REAL_PLAYER_JOINED";

                // Set up match with player
                Player player1 = PlayerDataStore.findPlayerByPlayerId(playerOne);
                Player player2 = PlayerDataStore.findPlayerByPlayerId(playerTwo);
                Core.startSession(roomId, Game, player1, player2);
                System.out.println("Game session " + roomId + " started on server");
                System.out.flush();
            }
        }
        if (roomId != null) {
            lastMatchType = matchType;
            lastMatchedRoomId = roomId;
            lastMatchedOpponentLabel = opponentLabel;
            System.out.printf("[Matchmaking] game=%s status=%s roomId=%s opponent=%s timeoutSeconds=%d%n", Game, matchType, roomId, opponentLabel, Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL.equals(matchType) ? 3 : 0);
        }
    }

    /**
     * Add a player to the queue
     * @param playerID the ID of the player object
     */
    public void AddPlayerToQueue(Integer playerID) throws IOException {
        if (PlayerDataStore.playerExists(playerID)){
            Player player = PlayerDataStore.findPlayerByPlayerId(playerID);
            synchronized (queueLock) {
                if (!QueueingPlayers.containsKey(player.getPlayerId())) {
                    QueueingPlayers.put(player.getPlayerId(), player);
                    enqueueTimes.put(player.getPlayerId(), System.currentTimeMillis());
                }
            }
        } else {
            throw new IllegalStateException("Player " + playerID + " does not exist");
        }
    }

    /**
     * Remove a player from the queue
     * @param PlayerID the ID of the player object
     */
    public void RemovePlayerFromQueue(Integer PlayerID) {
        synchronized (queueLock) {
            QueueingPlayers.remove(PlayerID);
            enqueueTimes.remove(PlayerID);
        }
    }

    /**
     * Reset the most recent match
     */
    public void resetLastMatchOutcome() {
        lastMatchType = "NONE";
        lastMatchedRoomId = "";
        lastMatchedOpponentLabel = "";
    }



    /**
     * Get the last match type
     * @return the last match type
     */
    public String getLastMatchType() {
        return lastMatchType;
    }

    /**
     * Get the last match session ID
     * @return the last match session ID
     */
    public String getLastMatchedRoomId() {
        return lastMatchedRoomId;
    }

    /**
     * Get the last match opponent label
     * @return the last match opponent label
     */
    public String getLastMatchedOpponentLabel() {
        return lastMatchedOpponentLabel;
    }

    /**
     * Get the size of the current matchmaking queue
     * @return the size of the queue
     */
    public int getQueueSize() {
        synchronized (queueLock) {
            return QueueingPlayers.size();
        }
    }

    /**
     * Kill the current thread
     */
    public void stop() {
        enqueueThread.interrupt();
    }
}

