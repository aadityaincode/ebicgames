package ca.ucalgary.seng300.platform;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.service.PlayerDataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class PlatformCoreTest {

	@TempDir
	Path tempDir;

	private PlatformCore platformCore;
	private Player player1;
	private Player player2;

	private String createEmptyPlayerFile() throws Exception {
		File file = tempDir.resolve("players.json").toFile();
		Files.writeString(file.toPath(), """
            { "players": [] }
            """);
		return file.getAbsolutePath();
	}

	private String createEmptyAuthFile() throws Exception {
		File file = tempDir.resolve("auth.json").toFile();
		Files.writeString(file.toPath(), """
                { "credentials": [] }
                """);
		return file.getAbsolutePath();
	}

	@BeforeEach
	void setUp() throws Exception {
		platformCore = ServerApp.getPlatformCore();
		platformCore.setPlayerDatabasePath(createEmptyPlayerFile());
		platformCore.setAuthenticationDatabasePath(createEmptyAuthFile());
		platformCore.initialize();

		player1 = new Player(101);
		player2 = new Player(102);
		PlayerDataStore.addPlayer(player1);
		PlayerDataStore.addPlayer(player2);
	}

	// reset player/auth database filepath after each test
	@AfterEach
	void resetPaths() {
		platformCore = ServerApp.getPlatformCore();
		platformCore.setPlayerDatabasePath("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
		platformCore.setAuthenticationDatabasePath("src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json");
	}

	@Test
	void startSession_rpsAlias() {
		assertDoesNotThrow(() -> platformCore.startSession("room-1", "Rock Paper Scissors", player1, player2));
	}

	@Test
	void startSession_connect4Alias() {
		assertDoesNotThrow(() -> platformCore.startSession("room-2", "ConnectFour", player1, player2));
	}
}
