package ca.ucalgary.seng300.service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.domain.Rank;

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
            //every time a new player joins the queue, compare them to the existing players in the queue
            //limit the number of people that can join the queue: queue full!
            //that way you avoid crazy O(n) search times
            //while queueingPlayers between 2-10
            //get first player in the queue and compare them to everybody in the queue
            //hopefully if two incompatible people are in the queue it will just time out

            if (QueueingPlayers.size() >= 2) {
                Iterator<Integer> playerIds = QueueingPlayers.keySet().iterator();
                Integer playerOne = playerIds.next();
                //compare the players
//everything in if block, break
//takes us out to the while loop
//try matching the remaining players
                for (Iterator<Integer> it = playerIds; it.hasNext(); ) {
                    Integer playerTwo = it.next();
                    if (canPlay(playerOne, playerTwo)){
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
                        break;
                    }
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
     */

    // Adds a Player to the Queue
    public void AddPlayerToQueue(Integer playerID) throws IOException {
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

    private boolean canPlay(Integer player1, Integer player2) throws IOException {
        if (Objects.equals(player1, player2)){
            return false;
        }
        Rank rank1 = PlayerDataStore.findPlayerByPlayerId(player1).getGlobalRank();
        Rank rank2 = PlayerDataStore.findPlayerByPlayerId(player2).getGlobalRank();
        if (rank1 == Rank.BRONZE) {
            return (rank2 == Rank.SILVER || rank2 == Rank.BRONZE);
        }
        if (rank1 == Rank.SILVER){
            return (rank2 == Rank.BRONZE || rank2 == Rank.GOLD || rank2 == Rank.SILVER);
        }
        if (rank1 == Rank.GOLD){
            return (rank2 == Rank.SILVER || rank2 == Rank.PLATINUM || rank2 == Rank.GOLD);
        }
        if (rank1 == Rank.PLATINUM){
            return (rank2 == Rank.GOLD || rank2 == Rank.DIAMOND|| rank2 == Rank.PLATINUM);
        }
        if (rank1 == Rank.DIAMOND){
            return (rank2 == Rank.PLATINUM || rank2 == Rank.MASTER|| rank2 == Rank.DIAMOND);
        }
        if (rank1 == Rank.MASTER){
            return (rank2 == Rank.DIAMOND || rank2 == Rank.GRANDMASTER || rank2 == Rank.MASTER);
        }
        if (rank1 == Rank.GRANDMASTER) {
            return (rank2 == Rank.MASTER || rank2 == Rank.GRANDMASTER);
        }
        return false;
    }

}

