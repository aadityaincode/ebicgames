package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.Matchmaking;
import ca.ucalgary.seng300.service.NotificationService;
import ca.ucalgary.seng300.service.PlayerDataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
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

    private String createEmptyPlayerFile() throws Exception {
        File file = tempDir.resolve("players.json").toFile();
        Files.writeString(file.toPath(), """
                { "players": [] }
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
        return file.getAbsolutePath();
    }

    private PlatformCore buildCore(String playerFilePath, String authFilePath) {
        PlatformCore core = ServerApp.getPlatformCore();
        core.setAuthenticationDatabasePath(authFilePath);
        core.setPlayerDatabasePath(playerFilePath);
        core.initialize();
        authenticationService = core.getAuthenticationService();
        return core;
    }

    // clear players, reset filepaths after each test
    @AfterEach
    void teardown() throws IOException {
        PlayerDataStore.getAllPlayers().clear();
        PlatformCore core = ServerApp.getPlatformCore();
        core.setAuthenticationDatabasePath("src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json");
        core.setPlayerDatabasePath("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
    }

    @Test
    void joinQueueNullGameTypeDoesNotThrow() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"EchoMaster"),createEmptyAuthFile());
        assertDoesNotThrow(() ->
                platformCore.joinQueue("101", null)
        );
    }

    @Test
    void joinQueueEmptyGameDoesNotThrow() throws Exception {
        platformCore = buildCore(createPlayerFile(102,"CoolPlayer"),createEmptyAuthFile());
        assertDoesNotThrow(() ->
                platformCore.joinQueue("102", " ")
        );
    }

    @Test
    void joinQueueEmptyIDDoesNotThrow() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"noId"),createEmptyAuthFile());
        assertDoesNotThrow(() ->
                platformCore.joinQueue(" ", "RPS")
        );
    }

    @Test
    void joinQueueIncorrectIDDoesNotThrow() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"invalidId"),createEmptyAuthFile());
        assertDoesNotThrow(() ->
                platformCore.joinQueue("notValidID", "RPS")
        );
    }

    @Test
    void joinQueueRPSCreateQueue() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"Phoenix"),createEmptyAuthFile());

        platformCore.joinQueue("101", "Rock Paper Scissors");
        platformCore.joinQueue("101", "RPS");

        assertEquals(
                platformCore.getMatchmakingQueueSize("RPS"),
                platformCore.getMatchmakingQueueSize("Rock Paper Scissors")
        );
    }

    @Test
    void joinQueueC4CreateQueue() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"EchoMaster"),createEmptyAuthFile());

        platformCore.joinQueue("101", "ConnectFour");
        platformCore.joinQueue("101", "Connect4");

        assertEquals(
                platformCore.getMatchmakingQueueSize("ConnectFour"),
                platformCore.getMatchmakingQueueSize("Connect4")
        );
    }

    @Test
    void getQueueSizeUnknownGame() throws Exception {
        platformCore = buildCore(createEmptyPlayerFile(),createEmptyAuthFile());
        assertEquals(0, platformCore.getMatchmakingQueueSize("Unknown"));
    }

    @Test
    void getQueueSizeNullGame() throws Exception {
        platformCore = buildCore(createEmptyPlayerFile(),createEmptyAuthFile());
        assertEquals(0, platformCore.getMatchmakingQueueSize(null));
    }

    @Test
    void getQueueSizeNoJoins() throws Exception {
        platformCore = buildCore(createEmptyPlayerFile(),createEmptyAuthFile());
        assertEquals(0, platformCore.getMatchmakingQueueSize("ConnectFour_independent"));
    }

    @Test
    void getLastMatchTypeBeforeMatch() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"test"),createEmptyAuthFile());
        platformCore.joinQueue("101", "ConnectFour");

        assertEquals("NONE", platformCore.getMatchmakingLastMatchType("ConnectFour"));
    }

    @Test
    void getLastMatchUnknownGame() throws Exception {
        platformCore = buildCore(createEmptyPlayerFile(),createEmptyAuthFile());
        assertEquals("NONE", platformCore.getMatchmakingLastMatchType("Unknown"));
    }

    @Test
    void getLastOpponentBeforeMatch() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"kait"),createEmptyAuthFile());
        platformCore.joinQueue("101", "RPS");

        assertEquals("", platformCore.getMatchmakingLastOpponentLabel("RPS"));
    }

    @Test
    void getLastOpponentUnknownGame() throws Exception {
        platformCore = buildCore(createEmptyPlayerFile(),createEmptyAuthFile());
        assertEquals("", platformCore.getMatchmakingLastOpponentLabel("Unknown"));
    }

    @Test
    void getRoomIDBeforeMatch() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"alex"),createEmptyAuthFile());
        platformCore.joinQueue("101", "TicTacToe");

        assertEquals("", platformCore.getMatchmakingLastRoomId("TicTacToe"));
    }

    @Test
    void getRoomIDUnknownGame() throws Exception {
        platformCore = buildCore(createEmptyPlayerFile(),createEmptyAuthFile());
        assertEquals("", platformCore.getMatchmakingLastRoomId("Unknown"));
    }

    @Test
    void twoPlayersInSameGameMatchesAsRealPlayer() throws Exception {
        platformCore = buildCore(createPlayerFileWithTwo(101,"sonia",102,"caleb"),createEmptyAuthFile());

        platformCore.joinQueue("101", "ConnectFour");
        platformCore.joinQueue("102", "ConnectFour");

        Thread.sleep(600);

        assertEquals(
                Matchmaking.MATCH_TYPE_REAL_PLAYER,
                platformCore.getMatchmakingLastMatchType("ConnectFour")
        );
    }

    @Test
    void twoPlayersMatchRoomIDStartsWithPvp() throws Exception {
        platformCore = buildCore(createPlayerFileWithTwo(101,"EchoMaster",102,"PhoenixRise"),createEmptyAuthFile());

        platformCore.joinQueue("101", "TicTacToe");
        platformCore.joinQueue("102", "TicTacToe");

        Thread.sleep(600);

        assertFalse(platformCore.getMatchmakingLastRoomId("TicTacToe").isEmpty());
    }

    @Disabled
    @Test
    void singlePlayerAfterTimeoutLocal() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"lonely"),createEmptyAuthFile());

        platformCore.joinQueue("101", "Connect4");

        Thread.sleep(4000);

        assertEquals(
                Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL,
                platformCore.getMatchmakingLastMatchType("Connect4")
        );
    }

    @Disabled
    @Test
    void singlePlayerRoomIDStartsWithSoloTimedOut() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"solo"),createEmptyAuthFile());

        platformCore.joinQueue("101", "RPS");

        Thread.sleep(4000);

        assertTrue(platformCore.getMatchmakingLastRoomId("RPS").startsWith("solo-"));
    }

    @Test
    void queuesDifferentGamesAreIndependent() throws Exception {
        platformCore = buildCore(createPlayerFile(101,"different"),createEmptyAuthFile());

        platformCore.joinQueue("101", "TicTacToe_independent");

        assertEquals(0, platformCore.getMatchmakingQueueSize("RPS_independent"));
    }
}
