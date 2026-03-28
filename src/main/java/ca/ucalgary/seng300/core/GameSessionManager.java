package ca.ucalgary.seng300.core;

import ca.ucalgary.seng300.game.engine.CFourGameEngine;
import ca.ucalgary.seng300.game.engine.GameEngine;
import ca.ucalgary.seng300.game.engine.RPSGameEngine;
import ca.ucalgary.seng300.game.engine.TTTGameEngine;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.MatchResult;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Primary service for handling game sessions using session IDs and players
 * @author Caleb Gacek (caleb.gacek@ucalgary.ca)
 * @version 1.0
 */

public class GameSessionManager {
    /**
     * Initializes the game session that players will join to play a specified game
     *
     * @param roomId the ID representing the room in which the session will take place
     * @param gameType the type of game that will be played
     */
    private final Map<String, Object> sessionStates = new HashMap<String, Object>();
    private final Map<String, GameEngine> sessionEngines = new HashMap<>();
    private final Map<String, Player[]> sessionPlayers = new HashMap<>();
    private final String filePath = "src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json";

    public void startSession(String roomId, String gameType) {
        GameEngine engine = switch (gameType) {
            case "RPS" -> new RPSGameEngine();
            case "TicTacToe" -> new TTTGameEngine();
            case "Connect4" -> new CFourGameEngine();
            default -> throw new IllegalStateException("Unexpected value: " + gameType);
        };
        sessionEngines.put(roomId, engine);
    }

    /**
     * Takes a player's move and returns an event to be processed by the platform core
     *
     * @param sessionId the ID representing the session in which the move is being played
     * @param playerId  the ID of the player making the move
     * @param move      a string representing the move made by the player
     * @return an event to be processed, representing the game after the move is made
     */
    public GameStateUpdate submitMove(String sessionId, String playerId, String move) throws IOException {
        GameEngine engine = sessionEngines.get(sessionId);
        Object state = sessionStates.get(sessionId);
        Player[] players = sessionPlayers.get(sessionId);

        if (engine == null || state == null || players == null) {
            return new GameStateUpdate(
                    null, sessionId, "INVALID_MOVE",
                    playerId, List.of(playerId)
            );
        }

        if (!engine.validateMove(move, state)) {
            return new GameStateUpdate(
                    state, sessionId, "INVALID_MOVE",
                    playerId, List.of(playerId)
            );
        }

        Object newState = engine.applyMove(move, state);
        sessionStates.put(sessionId, newState);

        List<String> recipients = List.of(
                String.valueOf(players[0].getPlayerId()),
                String.valueOf(players[1].getPlayerId())
        );

        if (engine.evaluateEnd(newState)) {

            String winnerId = engine.getWinnerId(newState);
            for (Player player : players) {
                String pid = String.valueOf(player.getPlayerId());
                MatchResult result;
                if ("TIE".equals(winnerId)) {
                    result = MatchResult.TIE;
                } else if (pid.equals(winnerId)) {
                    result = MatchResult.WIN;
                } else {
                    result = MatchResult.LOSS;
                }
                int opponentMMR;
                if (players[0].getPlayerId() == player.getPlayerId()) {
                    //Current player is players[0] so opponent is players[1]
                    opponentMMR = players[1].getGlobalMMR();
                } else {
                    opponentMMR = players[0].getGlobalMMR();
                }
                player.recordMatch(engine.getGameType(), result, opponentMMR);
                PlayerDataStore.updatePlayer(player);
            }
            endSession(sessionId);

            return new GameStateUpdate(
                    newState, sessionId, "GAME_OVER",
                    winnerId, recipients
            );
        }
        String nextPlayerId = engine.getNextPlayerId(newState);
        return new GameStateUpdate(
                newState, sessionId, "MOVE_APPLIED",
                nextPlayerId, recipients
        );
    }

    /**
     * Returns true if the given game session exists
     *
     * @param sessionId: the session to check
     * @return true if the session is active
     */
    public boolean hasSession(String sessionId) {
        return sessionId != null
                && sessionStates.containsKey(sessionId)
                && sessionEngines.containsKey(sessionId)
                && sessionPlayers.containsKey(sessionId);
    }

    /**
     * Returns the canonical game type for an acitve session
     * @param sessionId
     * @return
     */
    public String getSessionGameType(String sessionId) {
        GameEngine engine = sessionEngines.get(sessionId);
        if (engine == null) {
            return null;
        }
        if (engine instanceof TTTGameEngine) {
            return "TicTacToe";
        }
        if (engine instanceof RPSGameEngine) {
            return "RPS";
        }
        if (engine instanceof CFourGameEngine) {
            return "Connect4";
        }
        return null;
    }


    /**
     * Concludes a specified session containing the players of a game
     * @param sessionId the ID representing the session that will be closing
     */
    public void endSession(String sessionId) {
        sessionStates.remove(sessionId);
        sessionPlayers.remove(sessionId);
        sessionEngines.remove(sessionId);
    }
}
