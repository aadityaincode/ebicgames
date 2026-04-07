package ca.ucalgary.seng300.platform;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.api.Test;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;

public class PlatformCoreTest {

	@Test
	void startSession_rpsAlias() {
		PlatformCore core = new PlatformCore();
		Player player1 = new Player("1");
		Player player2 = new Player("2");
		assertDoesNotThrow(() -> core.startSession("room-1", "Rock Paper Scissors", player1, player2));
	}

	@Test
	void startSession_connect4Alias() {
		PlatformCore core = new PlatformCore();
		Player player1 = new Player("1");
		Player player2 = new Player("2");
		assertDoesNotThrow(() -> core.startSession("room-2", "ConnectFour", player1, player2));
	}
}
