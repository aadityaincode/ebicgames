package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.Matchmaking;
import ca.ucalgary.seng300.service.NotificationService;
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

    private String createAuthFileWithUser(String username, String password) throws Exception {
        File file = tempDir.resolve("auth.json").toFile();
        Files.writeString(file.toPath(), """
                {
                  "credentials": [
                    {
                      "playerId": 101,
                      "username": "%s",
                      "hashedPassword": "%s"
                    }
                  ]
                }
                """.formatted(username, password));
        return file.getAbsolutePath();
    }


    private String createPlayerFile(int playerId, String username) throws Exception {
        File file = tempDir.resolve("players.json").toFile();
        Files.writeString(file.toPath(), """
                {
                  "players": [
                    {
                      "playerId": %d,
                      "username": "%s"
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
                    { "playerId": %d, "username": "%s" },
                    { "playerId": %d, "username": "%s" }
                  ]
                }
                """.formatted(id1, name1, id2, name2));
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
        platformCore = buildCore(createAuthFileWithUser("EchoMaster", "echomaster345"));
        assertDoesNotThrow(() ->
            platformCore.joinQueue("101", null, createEmptyAuthFile())
        );
    }

    @Test
    void joinQueueEmptyGameDoesNotThrow() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("CoolPlayer", "cool123"));
        assertDoesNotThrow(() ->
                platformCore.joinQueue("102", " ", createEmptyAuthFile())
        );
    }

    @Test
    void joinQueueEmptyIDDoesNotThrow() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("noId", "noId99"));
        assertDoesNotThrow(() ->
                platformCore.joinQueue(" ", "RockPaperScissors", createEmptyAuthFile())
        );
    }

    @Test
    void joinQueueIncorrectIDDoesNotThrow() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("invalidId", "invalid209"));
        assertDoesNotThrow(() ->
                platformCore.joinQueue("notValidID", "RockPaperScissors", createEmptyAuthFile())
        );
    }

    @Test
    void joinQueueRPSCreateQueue() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("Phoenix", "phoenix56"));
        platformCore.joinQueue("102", "Rock Paper Scissors", createEmptyAuthFile());
        platformCore.joinQueue("102", "RPS", createEmptyAuthFile());

        assertEquals(
                platformCore.getMatchmakingQueueSize("RPS"),
                platformCore.getMatchmakingQueueSize("Rock Paper Scissors")
        );
    }

    @Test
    void joinQueueC4CreateQueue() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("tictactoe", "apple3"));
        platformCore.joinQueue("101", "ConnectFour", createEmptyAuthFile());
        platformCore.joinQueue("101", "Connect4", createEmptyAuthFile());

        assertEquals(
                platformCore.getMatchmakingQueueSize("ConnectFour"),
                platformCore.getMatchmakingQueueSize("Connect4")
        );
    }

    @Test
    void joinQueueTTTCreateQueue() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("EchoMaster", "echomaster345"));
        platformCore.joinQueue("101", "TicTacToe", createEmptyAuthFile());
        platformCore.joinQueue("101", "TTT", createEmptyAuthFile());

        assertEquals(
                platformCore.getMatchmakingQueueSize("TicTacToe"),
                platformCore.getMatchmakingQueueSize("TTT")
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
        platformCore = buildCore(createAuthFileWithUser("test", "test123"));
        platformCore.joinQueue("101", "ConnectFour", createEmptyAuthFile());

        assertEquals("NONE", platformCore.getMatchmakingLastMatchType("ConnectFour"));
    }

    @Test
    void getLastMatchUnknownGame() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("unknown", "mysterious233"));
        assertEquals("NONE", platformCore.getMatchmakingLastMatchType("Unknown"));
    }

    @Test
    void getLastOpponentBeforeMatch() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("kait", "kaitty16"));
        platformCore.joinQueue("101", "RockPaperScissors", createEmptyAuthFile());

        assertEquals("", platformCore.getMatchmakingLastOpponentLabel("RockPaperScissors"));
    }

    @Test
    void getLastOpponentUnknownGame() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("kait", "kaitty16"));
        assertEquals("", platformCore.getMatchmakingLastOpponentLabel("Unknown"));
    }

    @Test
    void getRoomIDBeforeMatch() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("alex", "alex99"));
        platformCore.joinQueue("101", "TicTacToe", createEmptyAuthFile());

        assertEquals("", platformCore.getMatchmakingLastRoomId("TicTacToe"));
    }

    @Test
    void getRoomIDUnknownGame() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("alex", "alex99"));
        assertEquals("", platformCore.getMatchmakingLastRoomId("Unknown"));
    }

    @Test
    void twoPlayersInSameGameMatchesAsRealPlayer() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("sonia", "sonia22"));
        platformCore = buildCore(createAuthFileWithUser("caleb", "caleb190"));

        platformCore.joinQueue("101", "ConnectFour", createEmptyAuthFile());
        platformCore.joinQueue("102", "ConnectFour", createEmptyAuthFile());

        Thread.sleep(600);

        assertEquals(
                Matchmaking.MATCH_TYPE_REAL_PLAYER,
                platformCore.getMatchmakingLastMatchType("ConnectFour")
        );
    }

    @Test
    void twoPlayersMatchRoomIDStartsWithPvp() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("EchoMaster", "echomaster345"));
        platformCore = buildCore(createAuthFileWithUser("PhoenixRise", "phoenixpass123"));

        platformCore.joinQueue("101", "TicTacToe", createEmptyAuthFile());
        platformCore.joinQueue("102", "TicTacToe", createEmptyAuthFile());

        Thread.sleep(600);

        assertTrue(platformCore.getMatchmakingLastRoomId("TicTacToe").startsWith("pvp-"));
    }

    @Test
    void singlePlayerAfterTimeoutLocal() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("lonely", "loney8281"));

        platformCore.joinQueue("101", "Connect4", createEmptyAuthFile());

        Thread.sleep(4000);

        assertEquals(
                Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL,
                platformCore.getMatchmakingLastMatchType("Connect4"));
    }

    @Test
    void singlePlayerRoomIDStartsWithSoloTimedOut() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("solo", "solo00"));

        platformCore.joinQueue("101", "RSP", createEmptyAuthFile());

        Thread.sleep(4000);

        assertTrue(platformCore.getMatchmakingLastRoomId("RSP").startsWith("solo-"));
    }

    @Test
    void queuesDifferentGamesAreIndependent() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("different", "quirky90"));

        platformCore.joinQueue("101", "TicTacToe", createEmptyAuthFile());
        assertEquals(0, platformCore.getMatchmakingQueueSize("RockPaperScissors"));
    }
}
