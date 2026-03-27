package ca.ucalgary.seng300.service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;

/**
     * Matchmaking Service that queues players based on the specific game type.
     * @author Denis Torjai
     * @version 1.0
     */

public abstract class Matchmaking {
    public static Map<String, ArrayList<Player>> playersQueuing;

    // Main matchmaking loop (constant)
    public static void matchmakingLoop() throws InterruptedException {
        while (true) {
            if (playersQueuing.size() > 1) {
                playersQueuing.forEach((gameType, players) -> {
                    if (players.size() >= 2) {
                        try {
                            Player player1 = players.get(0);
                            Player player2 = players.get(1);
                            String sessionId = PlatformSessionManager.createSession(player1.playerId, player2.playerId);
                            GameSessionManager.startSession(sessionId, players, gameType);
                            removePlayerFromQueue(gameType, player1.playerId);
                            removePlayerFromQueue(gameType, player2.playerId);
                        } catch (IOException e) {
                            System.out.println("Error occurred");
                        }
                    }
                });
            }
            TimeUnit.SECONDS.sleep(1);
        }
    }

    // Add player to matching
    public static void addPlayerToQueue(String gameType, int playerId) throws IOException {
        Player player = PlayerDataStore.findPlayerByPlayerId(playerId);
        if (player != null) {
            if (!playersQueuing.containsKey(gameType)) {
                playersQueuing.put(gameType, new ArrayList<>());
            }
            playersQueuing.get(gameType).add(player);
        }
    }

    // Remove player from queue
    public static void removePlayerFromQueue(String gameType, int playerId) throws IOException {
        Player player = PlayerDataStore.findPlayerByPlayerId(playerId);
        if (player != null) {
            playersQueuing.get(gameType).remove(player);
        }
    }
}

