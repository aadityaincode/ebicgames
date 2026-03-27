package ca.ucalgary.seng300.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

	// Waits for matchmaking to produce a match outcome, or fails on timeout.
	private static void waitForMatch(Matchmaking matchmaking, long timeoutMs) throws InterruptedException {
		long deadline = System.currentTimeMillis() + timeoutMs;
		while ("NONE".equals(matchmaking.getLastMatchType()) && System.currentTimeMillis() < deadline) {
			Thread.sleep(50);
		}
		if ("NONE".equals(matchmaking.getLastMatchType())) {
			throw new AssertionError("Match did not complete before timeout");
		}
	}

	@Test
	void startsRealPlayerMatchWhenSecondPlayerJoins() throws Exception {
		Matchmaking matchmaking = new Matchmaking("TicTacToe", new PlatformCore());
		Path dbPath = createTempPlayerDb();

		try {
			matchmaking.AddPlayerToQueue(101, dbPath.toString());
			matchmaking.AddPlayerToQueue(102, dbPath.toString());

			waitForMatch(matchmaking, 2500);

			assertTrue(matchmaking.getLastMatchedRoomId().startsWith("pvp-"));
			assertEquals(Matchmaking.MATCH_TYPE_REAL_PLAYER, matchmaking.getLastMatchType());
			assertEquals("REAL_PLAYER_JOINED", matchmaking.getLastMatchedOpponentLabel());
			assertEquals(0, matchmaking.getQueueSize());
		} finally {
			matchmaking.stop();
			Files.deleteIfExists(dbPath);
		}
	}

	@Test
	void startsTimeoutLocalMatchAfterTenSeconds() throws Exception {
		Matchmaking matchmaking = new Matchmaking("TicTacToe", new PlatformCore());
		Path dbPath = createTempPlayerDb();

		try {
			matchmaking.AddPlayerToQueue(101, dbPath.toString());

			waitForMatch(matchmaking, 12500); // leftover safety timeout

			assertTrue(matchmaking.getLastMatchedRoomId().startsWith("solo-"));
			assertEquals(Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL, matchmaking.getLastMatchType());
			assertEquals("LOCAL_SYSTEM_TIMEOUT", matchmaking.getLastMatchedOpponentLabel());
			assertEquals(0, matchmaking.getQueueSize());
		} finally {
			matchmaking.stop();
			Files.deleteIfExists(dbPath);
		}
	}
}
