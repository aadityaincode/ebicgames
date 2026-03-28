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
                Iterator<Integer> playerIds = QueueingPlayers.keySet().iterator();
                Integer playerOne = playerIds.next();
                Integer playerTwo = playerIds.next();

                QueueingPlayers.remove(playerOne);
                QueueingPlayers.remove(playerTwo);
                enqueueTimes.remove(playerOne);
                enqueueTimes.remove(playerTwo);

                roomId = "pvp-" + GenerateString();
                matchType = MATCH_TYPE_REAL_PLAYER;
                opponentLabel = "REAL_PLAYER_JOINED";

                Player player1 = PlayerDataStore.findPlayerByPlayerId(playerOne);
                Player player2 = PlayerDataStore.findPlayerByPlayerId(playerTwo);
                Core.startSession(roomId, Game, player1, player2);
            } else if (QueueingPlayers.size() == 1) {
                Integer waitingPlayerId = QueueingPlayers.keySet().iterator().next();
                Long enqueuedAt = enqueueTimes.get(waitingPlayerId);
                if (enqueuedAt != null && (System.currentTimeMillis() - enqueuedAt) >= SOLO_TIMEOUT_MS) {
                    QueueingPlayers.remove(waitingPlayerId);
                    enqueueTimes.remove(waitingPlayerId);

                    roomId = "solo-" + GenerateString();
                    matchType = MATCH_TYPE_TIMEOUT_LOCAL;
                    opponentLabel = "LOCAL_SYSTEM_TIMEOUT";

                    // TODO: only one player is accounted for
                    // Set player 2 to a null player or an AI bot?
                    // Right now player 2 is the player "EchoMaster" because why not
                    Player player1 = PlayerDataStore.findPlayerByPlayerId(waitingPlayerId);
                    Player player2 = PlayerDataStore.findPlayerByPlayerId(105);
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
    HashMap<Integer, Player> QueueingPlayers = new HashMap<>();
    private final Map<Integer, Long> enqueueTimes = new HashMap<>();

    /** Adds players to queue
     * @param playerID player to enqueue into the matchmaking
     * @param filePath file path for json player database
     */

    // Adds a Player to the Queue
    public void AddPlayerToQueue(Integer playerID, String filePath) throws IOException {
        // Retrieve Player Object by PlayerID
        // Temp Player Variable for Now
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

    // Removes Player from hashmap of players queueing

    /** Removes Player from Queue
     * @param PlayerID player to de-queue into the matchmaking
     */

    public void RemovePlayerFromQueue(Integer PlayerID) {
        synchronized (queueLock) {
            QueueingPlayers.remove(PlayerID);
            enqueueTimes.remove(PlayerID);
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

}

