package ca.ucalgary.seng300.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;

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

	// Simple wait for matchmaking to complete.
	private static void waitForMatch(long timeoutMs) throws InterruptedException {
		Thread.sleep(timeoutMs);
	}

	@Test
	void startSession_rpsAlias() {
		PlatformCore core = new PlatformCore();
		Player player1 = new Player(1);
		Player player2 = new Player(2);
		assertDoesNotThrow(() -> core.startSession("room-1", "Rock Paper Scissors", player1, player2));
	}

	@Test
	void startSession_connect4Alias() {
		PlatformCore core = new PlatformCore();
		Player player1 = new Player(1);
		Player player2 = new Player(2);
		assertDoesNotThrow(() -> core.startSession("room-2", "ConnectFour", player1, player2));
	}

	@Test
	void joinQueue_rpsAlias() throws Exception {
		PlatformCore core = new PlatformCore();
		Path dbPath = createSinglePlayerDb();

		try {
			core.joinQueue("101", "Rock Paper Scissors", dbPath.toString());
			waitForMatch(6_000);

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
			waitForMatch(6_000);

			assertTrue(core.getMatchmakingLastRoomId("Connect4").startsWith("solo-"));
		} finally {
			Files.deleteIfExists(dbPath);
		}
	}
}
