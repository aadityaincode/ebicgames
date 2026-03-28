package ca.ucalgary.seng300.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.ucalgary.seng300.domain.Player;
import org.junit.jupiter.api.Test;

import ca.ucalgary.seng300.core.PlatformCore;

public class PlatformCoreTest {

	// Creates a temporary player database file used by queue-related tests.
	private static Path createSinglePlayerDb() throws IOException {
		String json = """
				{
				  "players": [
					{
					  "playerId": 101,
					  "username": "solo",
					  "globalMMR": 100,
					  "status": true,
					  "statsByGame": {}
					}
				  ]
				}
				""";

		Path tempFile = Files.createTempFile("platformcore-db", ".json");
		Files.writeString(tempFile, json);
		return tempFile;
	}

	// Waits until matchmaking reports a result for the given game, or times out.
	private static void waitForMatch(PlatformCore core, String gameType, long timeoutMs) throws InterruptedException {
		long deadline = System.currentTimeMillis() + timeoutMs;
		while ("NONE".equals(core.getMatchmakingLastMatchType(gameType)) && System.currentTimeMillis() < deadline) {
			Thread.sleep(50);
		}
		if ("NONE".equals(core.getMatchmakingLastMatchType(gameType))) {
			throw new AssertionError("Match did not complete before timeout");
		}
	}

	@Test
	void startSession_rpsAlias() {
		PlatformCore core = new PlatformCore();
		Player playerOne = new Player(101);
		Player playerTwo = new Player(102);
		assertDoesNotThrow(() -> core.startSession("room-1", "Rock Paper Scissors", playerOne, playerTwo));
	}

	@Test
	void startSession_connect4Alias() {
		PlatformCore core = new PlatformCore();
		Player playerOne = new Player(101);
		Player playerTwo = new Player(102);
		assertDoesNotThrow(() -> core.startSession("room-2", "ConnectFour", playerOne, playerTwo));
	}

	@Test
	void joinQueue_rpsAlias() throws Exception {
		PlatformCore core = new PlatformCore();
		Path dbPath = createSinglePlayerDb();

		try {
			core.joinQueue("101", "Rock Paper Scissors", dbPath.toString());
			waitForMatch(core, "RPS", 6_000);

			assertTrue(core.getMatchmakingLastRoomId("RPS").startsWith("solo-"));
		} finally {
			Files.deleteIfExists(dbPath);
		}
	}

	@Test
	void joinQueue_connect4Alias() throws Exception {
		PlatformCore core = new PlatformCore();
		Path dbPath = createSinglePlayerDb();

		try {
			core.joinQueue("101", "ConnectFour", dbPath.toString());
			waitForMatch(core, "Connect4", 6_000);

			assertTrue(core.getMatchmakingLastRoomId("Connect4").startsWith("solo-"));
		} finally {
			Files.deleteIfExists(dbPath);
		}
	}
}
