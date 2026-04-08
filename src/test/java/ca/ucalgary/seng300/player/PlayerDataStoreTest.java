package ca.ucalgary.seng300.player;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.PlatformCore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;

public class PlayerDataStoreTest {
    @TempDir
    Path tempDir;

    private String filePath;
    private PlatformCore platformCore;

    // Minimal valid JSON to seed each test
    private static final String BASE_JSON = """
            {
              "players": [
                {
                  "playerId": 100001,
                  "username": "alphaWolf",
                  "password": "pass123",
                  "globalRank": "BRONZE",
                  "globalMMR": 420,
                  "statsByGame": {
                    "chess": {
                    "gameType": "ttt"
                    , "gamesPlayed": 12
                    ,"wins": 5
                    , "losses": 6
                    , "ties": 1
                     }
                  }
                },
                {
                  "playerId": 100002,
                  "username": "pixelKnight",
                  "password": "pass123",
                  "globalRank": "SILVER",
                  "globalMMR": 890,
                  "statsByGame": {
                    "chess": { "gameType": "ttt", "gamesPlayed": 20, "wins": 11, "losses": 7, "ties": 2 }
                  }
                }
              ]
            }
            """;

    @BeforeEach
    void setUp() throws IOException {
        platformCore = ServerApp.getPlatformCore();
        // Write fresh JSON to a temp file before each test
        Path tempFile = tempDir.resolve("players.json");
        Files.writeString(tempFile, BASE_JSON);
        this.filePath = tempFile.toString();
        platformCore.setPlayerDatabasePath(filePath);
    }

    // reset player database filepath after each test
    @AfterEach
    void resetPaths() {
        platformCore = ServerApp.getPlatformCore();
        platformCore.setPlayerDatabasePath("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
    }

    // -------------------------------------------------------------------------
    // getAllPlayers
    // -------------------------------------------------------------------------

    @Test
    void getAllPlayers_returnsCorrectCount() throws IOException {
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertEquals(2, players.size());
    }

    @Test
    void getAllPlayers_correctlyMapsUsername() throws IOException {
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertEquals("alphaWolf", players.get(0).getUsername());
    }

    @Test
    void getAllPlayers_correctlyMapsPlayerId() throws IOException {
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertEquals(100001, players.get(0).getPlayerId());
    }

    @Test
    void getAllPlayers_correctlyMapsMMR() throws IOException {
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertEquals(420, players.get(0).getGlobalMMR());
    }

    @Test
    void getAllPlayers_emptyFile_returnsEmptyList() throws IOException {
        Files.writeString(Path.of(this.filePath), "{ \"players\": [] }");
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertTrue(players.isEmpty());
    }

    // -------------------------------------------------------------------------
    // addPlayer
    // -------------------------------------------------------------------------

    @Test
    void addPlayer_increasesPlayerCount() throws IOException {
        Player newPlayer = new Player(100099);
        newPlayer.updateUsername("testUser");
        newPlayer.setPassword("pass123");
        newPlayer.setGlobalMMR(500);

        PlayerDataStore.addPlayer(newPlayer);

        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertEquals(3, players.size());
    }

    @Test
    void addPlayer_newPlayerIsRetrievable() throws IOException {
        Player newPlayer = new Player(100099);
        newPlayer.updateUsername("testUser");
        newPlayer.setPassword("pass123");
        newPlayer.setGlobalMMR(500);

        PlayerDataStore.addPlayer(newPlayer);

        Player retrieved = PlayerDataStore.findPlayerByPlayerId(100099);
        assertNotNull(retrieved);
        assertEquals("testUser", retrieved.getUsername());
    }

    @Test
    void addPlayer_persistsToSameFile() throws IOException {
        Player newPlayer = new Player(100099);
        newPlayer.updateUsername("testUser");
        newPlayer.setPassword("pass123");
        newPlayer.setGlobalMMR(500);

        PlayerDataStore.addPlayer(newPlayer);

        // Re-read the file from scratch to confirm it was persisted
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertTrue(players.stream().anyMatch(p -> p.getPlayerId() == 100099));
    }

    // -------------------------------------------------------------------------
    // removePlayer
    // -------------------------------------------------------------------------

    @Test
    void removePlayer_decreasesPlayerCount() throws IOException {
        PlayerDataStore.removePlayer(100001);
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertEquals(1, players.size());
    }

    @Test
    void removePlayer_correctPlayerIsRemoved() throws IOException {
        PlayerDataStore.removePlayer(100001);
        Player removed = PlayerDataStore.findPlayerByPlayerId(100001);
        assertNull(removed);
    }

    @Test
    void removePlayer_otherPlayersUnaffected() throws IOException {
        PlayerDataStore.removePlayer(100001);
        Player remaining = PlayerDataStore.findPlayerByPlayerId(100002);
        assertNotNull(remaining);
    }

    @Test
    void removePlayer_nonExistentId_doesNothing() throws IOException {
        PlayerDataStore.removePlayer(999999);
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        assertEquals(2, players.size()); // unchanged
    }

    // -------------------------------------------------------------------------
    // findPlayerByPlayerId
    // -------------------------------------------------------------------------

    @Test
    void findPlayerByPlayerId_returnsCorrectPlayer() throws IOException {
        Player player = PlayerDataStore.findPlayerByPlayerId(100002);
        assertNotNull(player);
        assertEquals("pixelKnight", player.getUsername());
    }

    @Test
    void findPlayerByPlayerId_nonExistentId_returnsNull() throws IOException {
        Player player = PlayerDataStore.findPlayerByPlayerId(999999);
        assertNull(player);
    }

    // -------------------------------------------------------------------------
    // playerExists
    // -------------------------------------------------------------------------

    @Test
    void playerExists_existingPlayer_returnsTrue() throws IOException {
        assertTrue(PlayerDataStore.playerExists(100001));
    }

    @Test
    void playerExists_nonExistentPlayer_returnsFalse() throws IOException {
        assertFalse(PlayerDataStore.playerExists(999999));
    }

    @Test
    void playerExists_afterRemoval_returnsFalse() throws IOException {
        PlayerDataStore.removePlayer(100001);
        assertFalse(PlayerDataStore.playerExists(100001));
    }

    @Test
    void playerExists_afterAdd_returnsTrue() throws IOException {
        Player newPlayer = new Player(100099);
        newPlayer.updateUsername("testUser");
        newPlayer.setPassword("pass123");
        newPlayer.setGlobalMMR(500);

        PlayerDataStore.addPlayer(newPlayer);
        assertTrue(PlayerDataStore.playerExists(100099));
    }

    // -------------------------------------------------------------------------
    // getActivePlayers
    // -------------------------------------------------------------------------

    @Test
    void getActivePlayers_noOnlinePlayers_returnsEmptyList() throws IOException {
        // Players loaded from JSON default to offline
        ArrayList<Player> active = PlayerDataStore.getActivePlayers();
        assertTrue(active.isEmpty());
    }
}
