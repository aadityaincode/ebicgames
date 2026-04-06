package ca.ucalgary.seng300.core;

import ca.ucalgary.seng300.game.engine.CFourGameEngine;
import ca.ucalgary.seng300.game.engine.GameEngine;
import ca.ucalgary.seng300.game.engine.RPSGameEngine;
import ca.ucalgary.seng300.game.engine.TTTGameEngine;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.MatchResult;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.state.TTTGameState;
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
    private final Map<String, Object> sessionStates = new HashMap<>();
    private final Map<String, GameEngine> sessionEngines = new HashMap<>();
    private final Map<String, Player[]> sessionPlayers = new HashMap<>();

    /**
     * Initializes the game session that players will join to play a specified game
     * @param roomId the ID representing the room in which the session will take place
     * @param gameType the type of game that will be played
     * @param player1 the first player
     * @param player2 the second player, possibly AI
     */
    public void startSession(String roomId, String gameType, Player player1, Player player2) {
        GameEngine engine = switch (gameType) {
            case "RPS" -> new RPSGameEngine();
            case "TicTacToe" -> new TTTGameEngine();
            case "Connect4" -> new CFourGameEngine();
            default -> throw new IllegalStateException("Unexpected value: " + gameType);
        };
        // Add Players into SessionPlayers.
        Player[] InSessionPlayers = {player1, player2};
        sessionPlayers.put(roomId,InSessionPlayers);
        sessionEngines.put(roomId, engine);
        sessionStates.put(roomId, engine.createInitialState(InSessionPlayers));
    }

    /**
     * Takes a player's move and returns an event to be processed by the platform core
     * @param sessionId the ID representing the session in which the move is being played
     * @param playerId the ID of the player making the move
     * @param move a string representing the move made by the player
     * @return an event to be processed, representing the game after the move is made
     */
    public GameStateUpdate submitMove(String sessionId, String playerId, String move) throws IOException {
        GameEngine engine = sessionEngines.get(sessionId);
        Object state = sessionStates.get(sessionId);
        Player[] players = sessionPlayers.get(sessionId);

        // Check for invalid session
        if (engine == null || state == null || players == null) {
            return new GameStateUpdate(
                    null, sessionId, "INVALID_MOVE",
                    playerId, List.of(playerId)
            );
        }
        // Check if move is valid
        if (!engine.validateMove(move, state)){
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

        // Check if game has ended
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
            return new GameStateUpdate(newState, sessionId, "GAME_OVER", winnerId, recipients);
        }
        String nextPlayerId = engine.getNextPlayerId(newState);
        return new GameStateUpdate(newState, sessionId, "MOVE_APPLIED", nextPlayerId, recipients);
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

    // TODO: remove this once finished
    /*
    // Returns Game State Info.
    public String GetGameStateInfo(String SessionID) {
        Object state = sessionStates.get(SessionID);
        GameEngine engine = sessionEngines.get(SessionID);

        if (state == null || engine == null) {
            return "INVALID_SESSION";
        }

        return switch (engine.getGameType()) {
            case "ttt" -> {
                // Parses Game board into "x,1,1|o,0,0" format. Returns String.
                TTTGameState tttState = (TTTGameState) state;
                char[][] board = tttState.getBoard();
                StringBuilder sb = new StringBuilder();
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        if (board[row][col] != '\u0000') {
                            if (!sb.isEmpty()) sb.append("|");
                            sb.append(board[row][col]).append(",").append(row).append(",").append(col);
                        }
                    }
                }
                yield sb.toString();
            }
            default -> "UNSUPPORTED_GAME";
        };

    }

    // Returns PlayerID of Current Turn
    public String GetCurrentTurn(String SessionID) {
        Object state = sessionStates.get(SessionID);
        GameEngine engine = sessionEngines.get(SessionID);

        if (state == null || engine == null) {
            return "INVALID_SESSION";
        }

        return switch (engine.getGameType()) {
            case "ttt" -> {
                TTTGameState tttState = (TTTGameState) state;
                yield tttState.getCurrentTurnId();
            }
            default -> "UNSUPPORTED_GAME";
        };

    }

    // Returns Winner ID
    public String GetWinnerID(String SessionID) {
        Object state = sessionStates.get(SessionID);
        GameEngine engine = sessionEngines.get(SessionID);

        if (state == null || engine == null) {
            return "INVALID_SESSION";
        }

        // Switch case based on Current Game Type
        return switch (engine.getGameType()) {
            case "ttt" -> {
                TTTGameState tttState = (TTTGameState) state;
                yield tttState.getWinnerId();
            }
            default -> "UNSUPPORTED_GAME";
        };

    }*/



    // Retrieve game session states
    public Map<String, Object> getSessionStates() { return sessionStates; }

    // Retrieve game session engines
    public Map<String, GameEngine> getSessionEngines() { return sessionEngines; }

    // Retrieve game session players
    public Map<String, Player[]> getSessionPlayers() { return sessionPlayers; }
}
