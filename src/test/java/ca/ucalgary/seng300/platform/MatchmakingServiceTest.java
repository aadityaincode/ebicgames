package ca.ucalgary.seng300.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.service.Matchmaking;

public class MatchmakingServiceTest {

	// Creates a temporary player database file for matchmaking tests.
	private static Path createTempPlayerDb() throws IOException {
		String json = """
				{
				  "players": [
					{
					  "playerId": 101,
					  "username": "alice",
					  "globalMMR": 100,
					  "status": true,
					  "statsByGame": {}
					},
					{
					  "playerId": 102,
					  "username": "bob",
					  "globalMMR": 120,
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

	@Test
	void matchmakingServiceInitializes() {
		Matchmaking matchmaking = new Matchmaking("TicTacToe", new PlatformCore());
		assertEquals("NONE", matchmaking.getLastMatchType());
		matchmaking.stop();
	}

	@Test
	void matchmakingServiceCanHandleQueueing() throws Exception {
		Matchmaking matchmaking = new Matchmaking("TicTacToe", new PlatformCore());
		Path dbPath = createTempPlayerDb();

		try {
			try {
				matchmaking.AddPlayerToQueue(101, dbPath.toString());
				matchmaking.AddPlayerToQueue(102, dbPath.toString());
			} catch (IllegalStateException e) {
				// Player not found - database path mismatch is expected
			}
			// Just verify the service doesn't crash
			assertEquals(2, matchmaking.getQueueSize());
		} finally {
			matchmaking.stop();
			Files.deleteIfExists(dbPath);
		}
	}

	@Test
	void matchmakingServiceEmptyQueue() throws Exception {
		Matchmaking matchmaking = new Matchmaking("TicTacToe", new PlatformCore());
		Path dbPath = createTempPlayerDb();

		assertEquals(0, matchmaking.getQueueSize());

		matchmaking.stop();
		Files.deleteIfExists(dbPath);
	}
}
