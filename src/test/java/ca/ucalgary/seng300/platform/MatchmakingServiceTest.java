package ca.ucalgary.seng300.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.service.Matchmaking;

public class MatchmakingServiceTest {

	@Test
	void startsRealPlayerMatchWhenSecondPlayerJoins() throws Exception {
		CapturingPlatformCore core = new CapturingPlatformCore();
		Matchmaking matchmaking = new Matchmaking("TicTacToe", core);
		Path dbPath = createTempPlayerDb();

		try {
			matchmaking.AddPlayerToQueue(101, dbPath.toString());
			matchmaking.AddPlayerToQueue(102, dbPath.toString());

			waitFor(() -> core.startCount.get() >= 1, 2500);

			assertTrue(core.lastRoomId.startsWith("pvp-"));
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
		CapturingPlatformCore core = new CapturingPlatformCore();
		Matchmaking matchmaking = new Matchmaking("TicTacToe", core);
		Path dbPath = createTempPlayerDb();

		try {
			matchmaking.AddPlayerToQueue(101, dbPath.toString());

			waitFor(() -> core.startCount.get() >= 1, 12_500);

			assertTrue(core.lastRoomId.startsWith("solo-"));
			assertEquals(Matchmaking.MATCH_TYPE_TIMEOUT_LOCAL, matchmaking.getLastMatchType());
			assertEquals("LOCAL_SYSTEM_TIMEOUT", matchmaking.getLastMatchedOpponentLabel());
			assertEquals(0, matchmaking.getQueueSize());
		} finally {
			matchmaking.stop();
			Files.deleteIfExists(dbPath);
		}
	}

	private static Path createTempPlayerDb() throws IOException {
		String json = """
				{
				  "players": [
					{
					  "playerId": 101,
					  "username": "alice",
					  "email": "alice@example.com",
					  "globalMMR": 100,
					  "status": true,
					  "statsByGame": {}
					},
					{
					  "playerId": 102,
					  "username": "bob",
					  "email": "bob@example.com",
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

	private static void waitFor(Check condition, long timeoutMs) throws Exception {
		long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
		while (System.nanoTime() < deadline) {
			if (condition.ok()) {
				return;
			}
			LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(50));
		}
		throw new AssertionError("Condition was not met before timeout");
	}

	@FunctionalInterface
	private interface Check {
		boolean ok();
	}

	private static class CapturingPlatformCore extends PlatformCore {
		private final AtomicInteger startCount = new AtomicInteger(0);
		private volatile String lastRoomId;

		@Override
		public void startSession(String roomId, String gameType) {
			lastRoomId = roomId;
			startCount.incrementAndGet();
		}
	}
}
