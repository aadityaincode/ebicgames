package ca.ucalgary.seng300.core;

import ca.ucalgary.seng300.domain.*;
import ca.ucalgary.seng300.game.CFourGameEngine;
import ca.ucalgary.seng300.game.GameEngine;
import ca.ucalgary.seng300.game.RPSGameEngine;
import ca.ucalgary.seng300.game.TTTGameEngine;

import java.util.ArrayList;

public abstract class GameSessionManager {
    public static ArrayList<GameEngine> activeGameEngines;

    // Find an active engine via client player
    public static GameEngine findActiveGameEngine(Player player) {
        for (GameEngine currentEngine : activeGameEngines) {
            if (currentEngine.getPlayers().contains(player)) {
                return currentEngine;
            }
        }
        return null;
    }

    // Start engine
    public static void startSession(String sessionId, ArrayList<Player> players, String gameType) {
        GameEngine engine = switch (gameType) {
            case "RPS" -> new RPSGameEngine(sessionId, players);
            case "C4" -> new CFourGameEngine();
            case "TTT" -> new TTTGameEngine();
            default -> throw new IllegalStateException("Unexpected value: " + gameType);
        };
        activeGameEngines.add(engine);
    }

    // Remove engine
    public static void endSession(String sessionId) {
        for (GameEngine engine : activeGameEngines) {
            if (engine.getSessionId().equals(sessionId)) {
                activeGameEngines.remove(engine);
            }
        }
    }
}
