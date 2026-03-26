package ca.ucalgary.seng300.platform;

import ca.ucalgary.seng300.core.GameSessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}
