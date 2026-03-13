package ca.ucalgary.seng300;

import java.util.HashMap;

public class Matchmaking {

    // Matchmaking Service

    // Variables
    public String Game;
    private Thread enqueueThread;

    // Initiates a matchmaking class for a game
    public Matchmaking(String gameType ) {
        this.Game = gameType;
        // Create a Thread and Call Matchmaking Function
        enqueueThread = Thread.startVirtualThread(() -> {
            matchmaking();
        });
    }

    private void matchmaking() {
        // Loop while the Thread exists
        while (!Thread.currentThread().isInterrupted()) {
            // Check Player Size and Matchmake if > players are queueing.
            if (QueueingPlayers.size() >= 2) {
                System.out.println("MATCH");
            }
            System.out.println("NOTMATCH");
            // After matchmaking, stop for 500 ms and recontinue loop.
            try {
                Thread.sleep(500);
            } catch (InterruptedException error) {
                break;
            }
        }
    }

    // Current Players Queueing
    HashMap<Integer, Player> QueueingPlayers = new HashMap<Integer, Player>();

    // Adds a Player to the Queue
    public void AddPlayerToQueue(Integer PlayerID) {
        // Retrieve Player Object by PlayerID
        // Temp Player Variable for Now
        Player TempPlayer = new Player(12345);
        QueueingPlayers.put(TempPlayer.getPlayerId(), TempPlayer); // Replace this later on with actual player
    }

    // Removes Player from hashmap of players queueing

    public void RemovePlayerFromQueue(Integer PlayerID) {
        QueueingPlayers.remove(PlayerID);
    }

    // Kill Thread
    public void stop() {
        enqueueThread.interrupt();
    }

}

