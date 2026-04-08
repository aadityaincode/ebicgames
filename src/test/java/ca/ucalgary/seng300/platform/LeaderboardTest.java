package ca.ucalgary.seng300.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.PlatformCore;
import javafx.collections.ObservableList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.Leaderboard;
import ca.ucalgary.seng300.service.PlayerDataStore;

public class LeaderboardTest {
    //setup code belongs to Quinn Schulz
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
                },
               {
                   "playerId" : 100003,
                   "username" : "PhoenixRise",
                   "globalMMR" : 1520,
                   "statsByGame" : {
                     "tictactoe" : {
                       "gameType" : "ttt",
                       "gamesPlayed" : 17,
                       "wins" : 8,
                       "losses" : 6,
                       "ties" : 3
                     },
                     "rps" : {
                       "gameType" : "rps",
                       "gamesPlayed" : 28,
                       "wins" : 14,
                       "losses" : 12,
                       "ties" : 2
                     },
                     "connect4" : {
                       "gameType" : "cfour",
                       "gamesPlayed" : 17,
                       "wins" : 10,
                       "losses" : 5,
                       "ties" : 2
                     }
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

    @Test
    void rankingIncludesAllPlayers() throws IOException {
        // Players loaded from JSON default to offline
        ArrayList<Player> unsorted = PlayerDataStore.getAllPlayers();

        for (int i = 0; i < 2; i++) {
            System.out.printf("%d. %s, %d\n", i, unsorted.get(i).getPlayerId(), unsorted.get(i).getGlobalMMR());
        }
        System.out.println("sorting");
        ObservableList<Player> sorted = Leaderboard.getTopPlayersByRank();
        //assertTrue();
        for (int i = 0; i < 2; i++) {
            System.out.printf("%d. %s, %d\n", i, sorted.get(i).getPlayerId(), sorted.get(i).getGlobalMMR());
        }




    }

    @Test
    void leaderboardIsSortedByRankDescending() throws IOException{
        ArrayList<Player> unsorted = PlayerDataStore.getAllPlayers();
        ObservableList<Player> sorted = Leaderboard.getTopPlayersByRank();

        assertNotNull(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue(sorted.get(i).getGlobalMMR()<sorted.get(i-1).getGlobalMMR());
        }

    }


    @Test
    void leaderboardIncludesAllRecordedPlayers() throws IOException{
        ArrayList<Player> unsorted = PlayerDataStore.getAllPlayers();
        ObservableList<Player> sorted = Leaderboard.getTopPlayersByRank();
        assertNotNull(sorted);
        List<Integer> unsortedIds = unsorted.stream().map(Player::getPlayerId).toList();
        List<Integer> sortedIds = sorted.stream().map(Player::getPlayerId).toList();
        assertTrue(unsortedIds.containsAll(sortedIds));
    }



    @Test
    void leaderboardHandlesEmptyPlayerDatabase() throws IOException {
        ArrayList<Player> players = PlayerDataStore.getAllPlayers();
        PlayerDataStore.removePlayer(players.get(0).getPlayerId());
        PlayerDataStore.removePlayer(players.get(1).getPlayerId());
        PlayerDataStore.removePlayer(players.get(2).getPlayerId());
        Leaderboard.getTopPlayersByRank();

    }





    @Test
    void leaderboardUpdatesWithPlayer() throws IOException{

    }

}
