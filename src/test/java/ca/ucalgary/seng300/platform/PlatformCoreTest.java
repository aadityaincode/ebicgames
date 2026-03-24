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

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.NotificationService;

public class PlatformCoreTest {

	@Test
	void startSession_canonicalizesRpsAlias() {
		CapturingGameSessionManager gsm = new CapturingGameSessionManager();
		PlatformCore core = createCore(gsm);

		core.startSession("room-1", "Rock Paper Scissors");

		assertEquals("RPS", gsm.lastGameType);
	}

	@Test
	void startSession_canonicalizesConnectFourAlias() {
		CapturingGameSessionManager gsm = new CapturingGameSessionManager();
		PlatformCore core = createCore(gsm);

		core.startSession("room-2", "ConnectFour");

		assertEquals("Connect4", gsm.lastGameType);
	}

	@Test
	void joinQueue_withRpsAlias_reachesStartSessionWithCanonicalType() throws Exception {
		CapturingGameSessionManager gsm = new CapturingGameSessionManager();
		PlatformCore core = createCore(gsm);
		Path dbPath = createSinglePlayerDb();

		try {
			core.joinQueue("101", "Rock Paper Scissors", dbPath.toString());
			waitFor(() -> gsm.startCount.get() >= 1, 6_000);

			assertEquals("RPS", gsm.lastGameType);
			assertTrue(gsm.lastRoomId.startsWith("solo-"));
		} finally {
			Files.deleteIfExists(dbPath);
		}
	}

	@Test
	void joinQueue_withConnectFourAlias_reachesStartSessionWithCanonicalType() throws Exception {
		CapturingGameSessionManager gsm = new CapturingGameSessionManager();
		PlatformCore core = createCore(gsm);
		Path dbPath = createSinglePlayerDb();

		try {
			core.joinQueue("101", "ConnectFour", dbPath.toString());
			waitFor(() -> gsm.startCount.get() >= 1, 6_000);

			assertEquals("Connect4", gsm.lastGameType);
			assertTrue(gsm.lastRoomId.startsWith("solo-"));
		} finally {
			Files.deleteIfExists(dbPath);
		}
	}

	private static PlatformCore createCore(GameSessionManager gsm) {
		return new PlatformCore(
				new AuthenticationService(),
				gsm,
				new NotificationService(),
				new PlatformSessionManager()
		);
	}

	private static Path createSinglePlayerDb() throws IOException {
		String json = """
				{
				  "players": [
					{
					  "playerId": 101,
					  "username": "solo",
					  "email": "solo@example.com",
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

	private static void waitFor(Check condition, long timeoutMs) {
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

	private static class CapturingGameSessionManager extends GameSessionManager {
		private final AtomicInteger startCount = new AtomicInteger(0);
		private volatile String lastRoomId = "";
		private volatile String lastGameType = "";

		@Override
		public void startSession(String roomId, String gameType) {
			lastRoomId = roomId;
			lastGameType = gameType;
			startCount.incrementAndGet();
		}
	}
}
