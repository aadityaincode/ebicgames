package ca.ucalgary.seng300.platform;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class GameSessionManagerTest {
    GameSessionManager gameSessionManager;

    @BeforeEach
    void setUp() {
        gameSessionManager = new GameSessionManager();
    }

    // --- startSession ---

    @Test
    void startSessionValidRPS() {
        assertDoesNotThrow(() -> gameSessionManager.startSession("room1","RPS"));
    }

    @Test
    void startSessionValidConnect4() {
        assertDoesNotThrow(() -> gameSessionManager.startSession("room1","Connect4"));
    }

    @Test
    void startSessionValidTicTacToe() {
        assertDoesNotThrow(() -> gameSessionManager.startSession("room1","TicTacToe"));
    }

    @Test
    void startSessionInvalidGameType() {
        assertThrows(IllegalStateException.class, () -> gameSessionManager.startSession("room1","game"));
    }

    // --- submitMove ---

    @Test
    void submitMoveNoSessionStarted_invalidMove() throws IOException {
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101:0");
        assertEquals("INVALID_MOVE",update.status);
    }

    //TODO: more submitMove tests once GameSessionManager is redone (it always returns INVALID_MOVE because sessionStates and sessionPlayers is never populated)

    // --- endSession ---

    @Test
    void endSessionNonExistentGame_doesNotThrow() {
        assertDoesNotThrow(() -> gameSessionManager.endSession("nonexistent"));
    }

    @Test
    void submitMoveAfterEndSession_nullPayload() throws IOException {
        gameSessionManager.startSession("room1", "Connect4");
        gameSessionManager.endSession("room1");
        GameStateUpdate update = gameSessionManager.submitMove("room1", "101", "101:0");
        assertNull(update.payload);
    }

}
