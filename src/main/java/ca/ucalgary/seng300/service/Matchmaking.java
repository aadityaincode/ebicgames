package ca.ucalgary.seng300.service;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;

import java.io.IOException;
import java.util.HashMap;
import java.util.Random;

/**
     * Matchmaking Service that queues players based on the specific game type.
     * @author Denis Torjai
     * @version 1.0
     */

public class Matchmaking {

    // Matchmaking Service

    // Variables
    private static final String RANDOM_CHARACTERS = "1234567890abcdefghijklmnopqrstuvwxyz";
    public String Game;
    private final Thread enqueueThread;
    private final PlatformCore Core;

    /** Initialized Matchmaking class
     * @param gameType the game that will be played
     */

    // Initiates a matchmaking class for a game
    public Matchmaking(String gameType, PlatformCore Core ) {
        this.Game = gameType;
        this.Core = Core;
        // Create a Thread and Call Matchmaking Function
        enqueueThread = Thread.startVirtualThread(() -> {
            matchmaking();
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

    private void matchmaking() {
        // Loop while the Thread exists
        while (!Thread.currentThread().isInterrupted()) {
            // Check Player Size and Matchmake if > players are queueing.
            if (QueueingPlayers.size() >= 2) {
                // Call Matchmaking Method and Put them against an Enemy NPC
                // Add Actual Matching Logic Later, Match with NPC
                Core.startSession("0", Game);
            }
            // After matchmaking, stop for 500 ms and recontinue loop.
            try {
                Thread.sleep(500);
            } catch (InterruptedException error) {
                break;
            }
        }
    }

    // Current Players Queueing
    HashMap<Integer, Player> QueueingPlayers = new HashMap<>();

    /** Adds players to queue
     * @param playerID player to enqueue into the matchmaking
     * @param filePath file path for json player database
     */

    // Adds a Player to the Queue
    public void AddPlayerToQueue(Integer playerID, String filePath) throws IOException {
        // Retrieve Player Object by PlayerID
        // Temp Player Variable for Now
        if (PlayerDataStore.playerExists(playerID, filePath)){
            Player player = PlayerDataStore.findPlayerByPlayerId(playerID, filePath);
            QueueingPlayers.put(player.getPlayerId(), player);
        } else {
            throw new IllegalStateException("Player " + playerID + " does not exist");
        }
    }

    // Removes Player from hashmap of players queueing

    /** Removes Player from Queue
     * @param PlayerID player to de-queue into the matchmaking
     */

    public void RemovePlayerFromQueue(Integer PlayerID) {
        QueueingPlayers.remove(PlayerID);
    }

    // Kill Thread
    public void stop() {
        enqueueThread.interrupt();
    }

}

