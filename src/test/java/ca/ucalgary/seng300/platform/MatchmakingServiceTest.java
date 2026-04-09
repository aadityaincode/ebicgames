package ca.ucalgary.seng300.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.service.Matchmaking;

import static org.junit.jupiter.api.Assertions.*;

public class MatchmakingServiceTest {

	private PlatformCore platformCore;
	private Matchmaking matchmaking;

	// Creates a temporary player database file for matchmaking tests.
	private static Path createTempPlayerDb() throws IOException {
		String json = """
				{
				  "players": [
					{
					  "playerId": 101,
					  "username": "alice",
					  "globalMMR": 1000,
					  "status": true,
					  "statsByGame": {}
					},
					{
					  "playerId": 102,
					  "username": "bob",
					  "globalMMR": 120,
					  "status": true,
					  "statsByGame": {}
					},
					{
					  "playerId": 103,
					  "username": "kevin",
					  "globalMMR": 350,
					  "status": true,
					  "statsByGame": {}
					}
				  ]
				}
				""";

		Path tempFile = Files.createTempFile("matchmaking-db", ".json");
		Files.writeString(tempFile, json);
		return tempFile;
	}

	@BeforeEach
	void setUp() throws Exception {
		platformCore = ServerApp.getPlatformCore();
		platformCore.setPlayerDatabasePath(createTempPlayerDb().toString());
		platformCore.initialize();
		matchmaking = new Matchmaking("TicTacToe", platformCore);
	}

	// reset player database filepath after each test
	@AfterEach
	void resetPaths() {
		matchmaking.stop();
		platformCore = ServerApp.getPlatformCore();
		platformCore.setPlayerDatabasePath("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
	}

	@Test
	void matchmakingServiceInitializes() {
		assertEquals("NONE", matchmaking.getLastMatchType());
	}

	@Test
	void matchmakingServiceCanHandleQueueing() throws Exception {
		matchmaking.AddPlayerToQueue(101);
		matchmaking.AddPlayerToQueue(102);

		assertEquals(2, matchmaking.getQueueSize());
	}

	@Test
	void matchmakingServiceEmptyQueue() throws Exception {
		assertEquals(0, matchmaking.getQueueSize());
	}


    @Test
    void compatiblePlayers(){

    }
    @Test
    void matchRankTest() throws IOException {
assertFalse(matchmaking.canPlay(101, 102));
assertTrue(matchmaking.canPlay(102, 103));
assertFalse(matchmaking.canPlay(101, 103));
    }




}
