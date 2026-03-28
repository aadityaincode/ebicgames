package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.Matchmaking;
import ca.ucalgary.seng300.service.NotificationService;
import ca.ucalgary.seng300.service.PlayerDataStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class MatchmakingFlowTest {
    private PlatformCore platformCore;
    private AuthenticationService authenticationService;

    @TempDir
    Path tempDir;

    private String createEmptyAuthFile() throws Exception {
        File file = tempDir.resolve("auth.json").toFile();
        Files.writeString(file.toPath(), """
                { "credentials": [] }
                """);
        return file.getAbsolutePath();
    }

    private String createPlayerFile(int playerId, String username) throws Exception {
        File file = tempDir.resolve("players.json").toFile();
        Files.writeString(file.toPath(), """
                {
                  "players": [
                    {
                      "playerId": %d,
                      "username": "%s",
                      "globalMMR": 100,
                      "status": true,
                      "statsByGame": {}
                    },
                    {
                      "playerId": 0,
                      "username": "AI",
                      "globalMMR": 0,
                      "status": true,
                      "statsByGame": {}
                    }
                  ]
                }
                """.formatted(playerId, username));
        PlayerDataStore.filePath = file.getAbsolutePath();
        return file.getAbsolutePath();
    }

    private String createPlayerFileWithTwo(int id1, String name1, int id2, String name2) throws Exception {
        File file = tempDir.resolve("players.json").toFile();
        Files.writeString(file.toPath(), """
                {
                  "players": [
                    { "playerId": %d, "username": "%s", "globalMMR": 100, "status": true, "statsByGame": {} },
                    { "playerId": %d, "username": "%s", "globalMMR": 100, "status": true, "statsByGame": {} },
                    { "playerId": 0, "username": "AI", "globalMMR": 0, "status": true, "statsByGame": {} }
                  ]
                }
                """.formatted(id1, name1, id2, name2));
        PlayerDataStore.filePath = file.getAbsolutePath();
        return file.getAbsolutePath();
    }

    private PlatformCore buildCore(String authFilePath) {
        authenticationService = new AuthenticationService();
        authenticationService.setAuthDatabaseFilePath(authFilePath);
        return new PlatformCore(
                authenticationService,
                new GameSessionManager(),
                new NotificationService(),
                new PlatformSessionManager()
        );
    }

    @Test
    void joinQueueNullGameTypeDoesNotThrow() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "EchoMaster");
        assertDoesNotThrow(() ->
                platformCore.joinQueue("101", null, playerDb)
        );
    }

    @Test
    void joinQueueEmptyGameDoesNotThrow() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(102, "CoolPlayer");
        assertDoesNotThrow(() ->
                platformCore.joinQueue("102", " ", playerDb)
        );
    }

    @Test
    void joinQueueEmptyIDDoesNotThrow() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "noId");
        assertDoesNotThrow(() ->
                platformCore.joinQueue(" ", "RPS", playerDb)
        );
    }

    @Test
    void joinQueueIncorrectIDDoesNotThrow() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "invalidId");
        assertDoesNotThrow(() ->
                platformCore.joinQueue("notValidID", "RPS", playerDb)
        );
    }

    @Test
    void joinQueueRPSCreateQueue() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "Phoenix");

        platformCore.joinQueue("101", "Rock Paper Scissors", playerDb);
        platformCore.joinQueue("101", "RPS", playerDb);

        assertEquals(
                platformCore.getMatchmakingQueueSize("RPS"),
                platformCore.getMatchmakingQueueSize("Rock Paper Scissors")
        );
    }

    @Test
    void joinQueueC4CreateQueue() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "EchoMaster");

        platformCore.joinQueue("101", "ConnectFour", playerDb);
        platformCore.joinQueue("101", "Connect4", playerDb);

        assertEquals(
                platformCore.getMatchmakingQueueSize("ConnectFour"),
                platformCore.getMatchmakingQueueSize("Connect4")
        );
    }

    @Test
    void getQueueSizeUnknownGame() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        assertEquals(0, platformCore.getMatchmakingQueueSize("Unknown"));
    }

    @Test
    void getQueueSizeNullGame() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        assertEquals(0, platformCore.getMatchmakingQueueSize(null));
    }

    @Test
    void getQueueSizeNoJoins() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        assertEquals(0, platformCore.getMatchmakingQueueSize("TicTacToe"));
    }

    @Test
    void getLastMatchTypeBeforeMatch() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "test");
        platformCore.joinQueue("101", "ConnectFour", playerDb);

        assertEquals("NONE", platformCore.getMatchmakingLastMatchType("ConnectFour"));
    }

    @Test
    void getLastMatchUnknownGame() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        assertEquals("NONE", platformCore.getMatchmakingLastMatchType("Unknown"));
    }

    @Test
    void getLastOpponentBeforeMatch() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "kait");
        platformCore.joinQueue("101", "RPS", playerDb);

        assertEquals("", platformCore.getMatchmakingLastOpponentLabel("RPS"));
    }

    @Test
    void getLastOpponentUnknownGame() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        assertEquals("", platformCore.getMatchmakingLastOpponentLabel("Unknown"));
    }

    @Test
    void getRoomIDBeforeMatch() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "alex");
        platformCore.joinQueue("101", "TicTacToe", playerDb);

        assertEquals("", platformCore.getMatchmakingLastRoomId("TicTacToe"));
    }

    @Test
    void getRoomIDUnknownGame() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        assertEquals("", platformCore.getMatchmakingLastRoomId("Unknown"));
    }

    @Test
    void twoPlayersInSameGameMatchesAsRealPlayer() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFileWithTwo(101, "sonia", 102, "caleb");

        platformCore.joinQueue("101", "ConnectFour", playerDb);
        platformCore.joinQueue("102", "ConnectFour", playerDb);

        Thread.sleep(600);

        assertEquals(
                Matchmaking.MATCH_TYPE_REAL_PLAYER,
                platformCore.getMatchmakingLastMatchType("ConnectFour")
        );
    }

    @Test
    void twoPlayersMatchRoomIDStartsWithPvp() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFileWithTwo(101, "EchoMaster", 102, "PhoenixRise");

        platformCore.joinQueue("101", "TicTacToe", playerDb);
        platformCore.joinQueue("102", "TicTacToe", playerDb);

        Thread.sleep(600);

        assertTrue(platformCore.getMatchmakingLastRoomId("TicTacToe").startsWith("pvp-"));
    }

    @Test
    void singlePlayerAfterTimeoutLocal() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "lonely");

        platformCore.joinQueue("101", "Connect4", playerDb);

        Thread.sleep(4000);

        assertEquals(
                Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL,
                platformCore.getMatchmakingLastMatchType("Connect4")
        );
    }

    @Test
    void singlePlayerRoomIDStartsWithSoloTimedOut() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "solo");

        platformCore.joinQueue("101", "RPS", playerDb);

        Thread.sleep(4000);

        assertTrue(platformCore.getMatchmakingLastRoomId("RPS").startsWith("solo-"));
    }

    @Test
    void queuesDifferentGamesAreIndependent() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        String playerDb = createPlayerFile(101, "different");

        platformCore.joinQueue("101", "TicTacToe", playerDb);

        assertEquals(0, platformCore.getMatchmakingQueueSize("RPS"));
    }
}
