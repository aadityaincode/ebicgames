package ca.ucalgary.seng300.platform;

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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameSessionManagerTest {

    @TempDir
    Path tempDir;

    GameSessionManager gameSessionManager;
    private PlatformCore platformCore;
    Player player1;
    Player player2;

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
        PlayerDataStore.addPlayer(player1);
        PlayerDataStore.addPlayer(player2);
    }

    // reset player database filepath after each test
    @AfterEach
    void resetPaths() {
        platformCore = ServerApp.getPlatformCore();
        platformCore.setPlayerDatabasePath("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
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
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,0");
        assertEquals("INVALID_MOVE",update.status);
    }

    @Test
    void submitMoveNoSessionStarted_nullPayload() throws IOException {
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","0,0");
        assertNull(update.payload);
    }

    // RockPaperScissors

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
    void submitInvalidMoveRPS_recipientExcludesOpponent() throws IOException {
        gameSessionManager.startSession("room1", "RPS", player1, player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1", "101", "InvalidMove,Rock");
        assertEquals(List.of("101"), update.recipients); // announce bad move only to submitter of invalid move
    }

    // TicTacToe

    @Test
    void submitValidMoveTTT_moveApplied() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","0,0");
        assertEquals("MOVE_APPLIED",update.status);
    }

    @Test
    void submitValidMoveTTT_notNullpayload() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","0,1");
        assertNotNull(update.payload);
    }

    @Test
    void submitInvalidMoveTTT_notNullpayload() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","5,5");
        assertNotNull(update.payload);
    }

    @Test
    void submitValidMoveTTT_accurateSessionID() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","1,2");
        assertEquals("room1",update.sessionId);
    }

    @Test
    void submitInvalidMoveTTT_invalidMove() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","2,3");
        assertEquals("INVALID_MOVE",update.status);
    }

    @Test
    void submitNullMoveTTT_invalidMove() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101",null);
        assertEquals("INVALID_MOVE",update.status);
    }

    @Test
    void submitValidMoveTTT_accurateRecipients() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","2,2");
        assertEquals(List.of("101","102"),update.recipients);
    }

    @Test
    void p1submitValidMoveTTT_activePlayerIDP2() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","1,1");
        assertEquals("102",update.activePlayerId); // next player to take a turn
    }

    @Test
    void p2MakesSameMoveAsP1TTT_p2ToGoAgain() throws IOException {
        gameSessionManager.startSession("room1","TicTacToe",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","0,0");
        update = gameSessionManager.submitMove("room1","102","0,0");
        assertEquals("INVALID_MOVE",update.status);
        assertEquals("102",update.activePlayerId); // player2 to go again because of invalid move
    }

    // ConnectFour

    @Test
    void submitValidMoveC4_moveApplied() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,0");
        assertEquals("MOVE_APPLIED",update.status);
    }

    @Test
    void submitValidMoveC4_notNullpayload() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,1");
        assertNotNull(update.payload);
    }

    @Test
    void submitInvalidMoveC4_notNullpayload() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,7");
        assertNotNull(update.payload);
    }

    @Test
    void submitValidMoveC4_accurateSessionID() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,6");
        assertEquals("room1",update.sessionId);
    }

    @Test
    void submitInvalidMoveC4_invalidMove() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,8");
        assertEquals("INVALID_MOVE",update.status);
    }

    @Test
    void submitInvalidMoveC4_nullMove() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101",null);
        assertEquals("INVALID_MOVE",update.status);
    }

    @Test
    void submitValidMoveC4_accurateRecipients() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,5");
        update = gameSessionManager.submitMove("room1","102","102,6");
        assertEquals(List.of("101","102"),update.recipients);
    }

    @Test
    void submitValidMoveC4_activePlayerIDPlayer2() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,1");
        assertEquals("102",update.activePlayerId); // next player to take a turn
    }

    @Test
    void chooseFullColC4_InvalidMovePlayerToGoAgain() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,0");
        update = gameSessionManager.submitMove("room1","102","102,0");
        update = gameSessionManager.submitMove("room1","101","101,0");
        update = gameSessionManager.submitMove("room1","102","102,0");
        update = gameSessionManager.submitMove("room1","101","101,0");
        update = gameSessionManager.submitMove("room1","102","102,0");
        update = gameSessionManager.submitMove("room1","101","101,0");
        assertEquals("INVALID_MOVE",update.status);
        assertEquals("101",update.activePlayerId); // player1 to go again because of invalid move
    }

    @Test
    void chooseAlmostFullColC4_validMove() throws IOException {
        gameSessionManager.startSession("room1","Connect4",player1,player2);
        GameStateUpdate update = gameSessionManager.submitMove("room1","101","101,0");
        update = gameSessionManager.submitMove("room1","102","102,0");
        update = gameSessionManager.submitMove("room1","101","101,0");
        update = gameSessionManager.submitMove("room1","102","102,0");
        update = gameSessionManager.submitMove("room1","101","101,0");
        update = gameSessionManager.submitMove("room1","102","102,0");
        assertEquals("MOVE_APPLIED",update.status);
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
        GameStateUpdate update = gameSessionManager.submitMove("room1", "101", "101,0");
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
        gameSessionManager.startSession("room1","RPS",player1,player2);
        gameSessionManager.endSession("room1");
        assertNull(gameSessionManager.getSessionStates().get("room1"));
    }

}
