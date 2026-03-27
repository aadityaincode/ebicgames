package ca.ucalgary.seng300.core;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import ca.ucalgary.seng300.domain.*;
import ca.ucalgary.seng300.service.*;

public abstract class PlatformSessionManager {
    public static Map<String, Player[]> activeSessions;

    // Create session for players
    public static String createSession(int playerId1, int playerId2) throws IOException {
        String sessionId = String.valueOf(Math.random());
        Player player1 = PlayerDataStore.findPlayerByPlayerId(playerId1);
        Player player2 = PlayerDataStore.findPlayerByPlayerId(playerId2);
        activeSessions.put(sessionId, new Player[]{player1, player2});
        return sessionId;
    }

    // Get players currently in session
    public static Player[] getPlayersFromSession(String sessionId) {
        return activeSessions.get(sessionId);
    }

    // Get session from player
    public static String getSessionIdFromPlayer(Player player) {
        AtomicReference<String> sessionId = new AtomicReference<>();
        activeSessions.forEach((key, value) -> {
            if (value[0].playerId == player.playerId) {
                sessionId.set(key);
            }
        });
        return sessionId.get();
    }
}