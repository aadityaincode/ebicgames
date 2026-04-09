package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class NotificationFlowTest {

    @Test
    public void testRequestQuitSetsStatuses() throws IOException {
        GameSessionManager manager = new GameSessionManager();

        // load two players
        Player p1 = PlayerDataStore.findPlayerByPlayerId(101);
        Player p2 = PlayerDataStore.findPlayerByPlayerId(102);
        assertNotNull(p1);
        assertNotNull(p2);
        // start a game session for the two players
        manager.startSession("room1", "TicTacToe", p1, p2);
        // player 1 requests to quit
        boolean result = manager.requestQuit("room1", "101");
        assertTrue(result);
        assertEquals("QUIT_PENDING_SELF", manager.getQuitStatus("room1", "101"));
        assertEquals("QUIT_PENDING_OPPONENT", manager.getQuitStatus("room1", "102"));
    }

    @Test
    public void testResumeQuitClearsStatuses() throws IOException {
        GameSessionManager manager = new GameSessionManager();

        // load two players
        Player p1 = PlayerDataStore.findPlayerByPlayerId(7549);
        Player p2 = PlayerDataStore.findPlayerByPlayerId(7550);
        assertNotNull(p1);
        assertNotNull(p2);
        // start a C4 session and put it into pending quit
        manager.startSession("room2", "Connect4", p1, p2);
        manager.requestQuit("room2", "7549");
        // player 1 chooses to resume the game
        boolean result = manager.resumeQuit("room2", "7549");
        assertTrue(result);
        assertEquals("NONE", manager.getQuitStatus("room2", "7549"));
        assertEquals("NONE", manager.getQuitStatus("room2", "7550"));
    }

    @Test
    public void testMoveBlockedWhileQuitPending() throws IOException {
        GameSessionManager manager = new GameSessionManager();

        // load two players
        Player p1 = PlayerDataStore.findPlayerByPlayerId(101);
        Player p2 = PlayerDataStore.findPlayerByPlayerId(102);
        assertNotNull(p1);
        assertNotNull(p2);
        // start a session and make player 1 request quit
        manager.startSession("room3", "TicTacToe", p1, p2);
        manager.requestQuit("room3", "101");
        // player 2 tries to make a move while quit is still pending
        GameStateUpdate update = manager.submitMove("room3", "102", "0,0");
        assertNotNull(update);
        assertEquals("INVALID_MOVE", update.status);
    }

    @Test
    public void testPlayerCanLoadBackIntoGameAfterResume() throws IOException {
        GameSessionManager manager = new GameSessionManager();

        // load two players
        Player p1 = PlayerDataStore.findPlayerByPlayerId(7549);
        Player p2 = PlayerDataStore.findPlayerByPlayerId(7550);
        assertNotNull(p1);
        assertNotNull(p2);
        // start a C4 session
        manager.startSession("room4", "Connect4", p1, p2);
        // player 1 quits, which creates the pending quit state
        manager.requestQuit("room4", "7549");
        // player 1 chooses to resume the game from the lobby popup
        boolean resumed = manager.resumeQuit("room4", "7549");
        assertTrue(resumed);
        assertEquals("NONE", manager.getQuitStatus("room4", "7549"));
        assertEquals("NONE", manager.getQuitStatus("room4", "7550"));
        // The session should still exist and still be the same game
        assertEquals("Connect4", manager.getGameType("room4"));
        assertNotNull(manager.getSessionPlayers().get("room4"));
    }
}