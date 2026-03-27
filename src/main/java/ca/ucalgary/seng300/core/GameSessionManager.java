package ca.ucalgary.seng300.core;

import ca.ucalgary.seng300.domain.*;
import ca.ucalgary.seng300.game.CFourGameEngine;
import ca.ucalgary.seng300.game.GameEngine;
import ca.ucalgary.seng300.game.RPSGameEngine;
import ca.ucalgary.seng300.ui.RockPaperScissorsController;

import java.util.ArrayList;

public abstract class GameSessionManager {
    public static ArrayList<GameEngine> activeGameEngines;

    // Start engine
    public static void startSession(String sessionId, ArrayList<Player> players, String gameType) {
        GameEngine engine = switch (gameType) {
            case "RPS" -> new RPSGameEngine(sessionId, players);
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
