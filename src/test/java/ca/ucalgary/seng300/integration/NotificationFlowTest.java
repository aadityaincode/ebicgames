package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class NotificationFlowTest {

    @TempDir
    Path tempDir;

    GameSessionManager gameSessionManager;
    private PlatformCore platformCore;
    Player player1;
    Player player2;
    Player player3;
    Player player4;

    private String createEmptyPlayerFile() throws Exception {
        File file = tempDir.resolve("players.json").toFile();
        Files.writeString(file.toPath(), """
            { "players": [] }
            """);
        return file.getAbsolutePath();
    }

    @BeforeEach
    void setUp() throws Exception {
        platformCore = ServerApp.getPlatformCore();
        platformCore.setPlayerDatabasePath(createEmptyPlayerFile());
        platformCore.initialize();
        gameSessionManager = new GameSessionManager();

        player1 = new Player(101);
        player2 = new Player(102);
        player3 = new Player(7549);
        player4 = new Player(7550);
        PlayerDataStore.addPlayer(player1);
        PlayerDataStore.addPlayer(player2);
        PlayerDataStore.addPlayer(player3);
        PlayerDataStore.addPlayer(player4);
    }

    // reset player database filepath after each test
    @AfterEach
    void resetPaths() {
        platformCore = ServerApp.getPlatformCore();
        platformCore.setPlayerDatabasePath("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
    }

    @Test
    public void testRequestQuitSetsStatuses() throws IOException {
        // load two players
        Player p1 = PlayerDataStore.findPlayerByPlayerId(101);
        Player p2 = PlayerDataStore.findPlayerByPlayerId(102);
        assertNotNull(p1);
        assertNotNull(p2);
        // start a game session for the two players
        gameSessionManager.startSession("room1", "TicTacToe", p1, p2);
        // player 1 requests to quit
        boolean result = gameSessionManager.requestQuit("room1", "101");
        assertTrue(result);
        assertEquals("QUIT_PENDING_SELF", gameSessionManager.getQuitStatus("room1", "101"));
        assertEquals("QUIT_PENDING_OPPONENT", gameSessionManager.getQuitStatus("room1", "102"));
    }

    @Test
    public void testResumeQuitClearsStatuses() throws IOException {
        // load two players
        Player p1 = PlayerDataStore.findPlayerByPlayerId(7549);
        Player p2 = PlayerDataStore.findPlayerByPlayerId(7550);
        assertNotNull(p1);
        assertNotNull(p2);
        // start a C4 session and put it into pending quit
        gameSessionManager.startSession("room2", "Connect4", p1, p2);
        gameSessionManager.requestQuit("room2", "7549");
        // player 1 chooses to resume the game
        boolean result = gameSessionManager.resumeQuit("room2", "7549");
        assertTrue(result);
        assertEquals("NONE", gameSessionManager.getQuitStatus("room2", "7549"));
        assertEquals("NONE", gameSessionManager.getQuitStatus("room2", "7550"));
    }

    @Test
    public void testMoveBlockedWhileQuitPending() throws IOException {
        // load two players
        Player p1 = PlayerDataStore.findPlayerByPlayerId(101);
        Player p2 = PlayerDataStore.findPlayerByPlayerId(102);
        assertNotNull(p1);
        assertNotNull(p2);
        // start a session and make player 1 request quit
        gameSessionManager.startSession("room3", "TicTacToe", p1, p2);
        gameSessionManager.requestQuit("room3", "101");
        // player 2 tries to make a move while quit is still pending
        GameStateUpdate update = gameSessionManager.submitMove("room3", "102", "0,0");
        assertNotNull(update);
        assertEquals("INVALID_MOVE", update.status);
    }

    @Test
    public void testPlayerCanLoadBackIntoGameAfterResume() throws IOException {
        // load two players
        Player p1 = PlayerDataStore.findPlayerByPlayerId(7549);
        Player p2 = PlayerDataStore.findPlayerByPlayerId(7550);
        assertNotNull(p1);
        assertNotNull(p2);
        // start a C4 session
        gameSessionManager.startSession("room4", "Connect4", p1, p2);
        // player 1 quits, which creates the pending quit state
        gameSessionManager.requestQuit("room4", "7549");
        // player 1 chooses to resume the game from the lobby popup
        boolean resumed = gameSessionManager.resumeQuit("room4", "7549");
        assertTrue(resumed);
        assertEquals("NONE", gameSessionManager.getQuitStatus("room4", "7549"));
        assertEquals("NONE", gameSessionManager.getQuitStatus("room4", "7550"));
        // The session should still exist and still be the same game
        assertEquals("Connect4", gameSessionManager.getGameType("room4"));
        assertNotNull(gameSessionManager.getSessionPlayers().get("room4"));
    }
}