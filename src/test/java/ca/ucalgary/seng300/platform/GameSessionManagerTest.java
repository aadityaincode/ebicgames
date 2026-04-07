package ca.ucalgary.seng300.platform;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameSessionManagerTest {
    GameSessionManager gameSessionManager;
    Player player1;
    Player player2;

    @BeforeEach
    void setUp() {
        gameSessionManager = new GameSessionManager();
        player1 = new Player("101");
        player2 = new Player("102");
    }

    // --- startSession ---

    @Test
    void startSessionValidRPS() {
        assertDoesNotThrow(() -> gameSessionManager.startSession("room1","RPS", player1,player2));
    }

    @Test
    void startSessionValidConnect4() {
        assertDoesNotThrow(() -> gameSessionManager.startSession("room1","Connect4", player1,player2));
    }

    @Test
    void startSessionValidTicTacToe() {
        assertDoesNotThrow(() -> gameSessionManager.startSession("room1","TicTacToe",player1,player2));
    }

    @Test
    void startSessionInvalidGameType() {
        assertThrows(IllegalStateException.class, () -> gameSessionManager.startSession("room1","game",player1,player2));
    }

    @Test
    void startSessionValidRPS_engineIsAdded() {
        gameSessionManager.startSession("room1", "RPS", player1, player2);
        assertNotNull(gameSessionManager.getSessionEngines().get("room1"));
    }

    @Test
    void startSessionValidRPS_stateIsInitialized() {
        gameSessionManager.startSession("room1", "RPS", player1, player2);
        assertNotNull(gameSessionManager.getSessionStates().get("room1"));
    }

    @Test
    void startSessionValidRPS_playersAreAdded() {
        gameSessionManager.startSession("room1", "RPS", player1, player2);
        assertNotNull(gameSessionManager.getSessionPlayers().get("room1"));
    }

    // --- submitMove ---

    @Test
    void submitMoveNoSessionStarted_invalidMove() throws IOException {
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101:0");
        assertEquals("INVALID_MOVE",update.status);
    }

    @Test
    void submitMoveNoSessionStarted_nullPayload() throws IOException {
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","0,0");
        assertNull(update.payload);
    }

    @Test
    void submitValidMoveRPS_moveApplied() throws IOException {
        gameSessionManager.startSession("room1","RPS",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","Paper,Paper");
        assertEquals("MOVE_APPLIED",update.status);
    }

    @Test
    void submitValidMoveRPS_notNullpayload() throws IOException {
        gameSessionManager.startSession("room1","RPS",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","Rock,Scissors");
        assertNotNull(update.payload);
    }

    @Test
    void submitInvalidMoveRPS_notNullpayload() throws IOException {
        gameSessionManager.startSession("room1","RPS",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","InvalidMove,Scissors");
        assertNotNull(update.payload);
    }

    @Test
    void submitValidMoveRPS_accurateSessionID() throws IOException {
        gameSessionManager.startSession("room1","RPS",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","Paper,Scissors");
        assertEquals("room1",update.sessionId);
    }

    @Test
    void submitInvalidMoveRPS_invalidMove() throws IOException {
        gameSessionManager.startSession("room1","RPS",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","Rock,InvalidMove");
        assertEquals("INVALID_MOVE",update.status);
    }

    @Test
    void submitInvalidMoveRPS_nullMove() throws IOException {
        gameSessionManager.startSession("room1","RPS",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101",null);
        assertEquals("INVALID_MOVE",update.status);
    }

    @Test
    void submitValidMoveRPS_accurateRecipients() throws IOException {
        gameSessionManager.startSession("room1","RPS",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","Scissors,Scissors");
        assertEquals(List.of("101","102"),update.recipients);
    }

    @Test
    void submitValidMoveRPS_activePlayerIDEmptyAsRPSHasNoTurns() throws IOException {
        gameSessionManager.startSession("room1","RPS",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","Paper,Rock");
        assertEquals("",update.activePlayerId); // no other player taking a turn
    }

    @Test
    void submitInvalidMove_recipientExcludesOpponent() throws IOException {
        gameSessionManager.startSession("room1", "RPS", player1, player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1", "101", "InvalidMove,Rock");
        assertEquals(List.of("101"), update.recipients); // announce bad move only to submitter of invalid move
    }

    // --- endSession ---

    @Test
    void endSessionNonExistentGame_doesNotThrow() {
        assertDoesNotThrow(() -> gameSessionManager.endSession("nonexistent"));
    }

    @Test
    void submitMoveAfterEndSession_nullPayload() throws IOException {
        gameSessionManager.startSession("room1", "Connect4",player1,player2);
        gameSessionManager.endSession("room1");
        GameStateUpdate update = gameSessionManager.submitMove("room1", "101", "101:0");
        assertNull(update.payload);
    }

    @Test
    void endSessionClearsEngine() {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        gameSessionManager.endSession("room1");
        assertNull(gameSessionManager.getSessionEngines().get("room1"));
    }

    @Test
    void endSessionClearsPlayers() {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        gameSessionManager.endSession("room1");
        assertNull(gameSessionManager.getSessionPlayers().get("room1"));
    }

    @Test
    void endSessionClearsState() {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        gameSessionManager.endSession("room1");
        assertNull(gameSessionManager.getSessionStates().get("room1"));
    }

}
