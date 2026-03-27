package ca.ucalgary.seng300.player;

import ca.ucalgary.seng300.domain.GameStats;
import ca.ucalgary.seng300.domain.MatchResult;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.domain.Rank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {
    private Player player;

    @BeforeEach
    void setup() {
        player = new Player(100);
    }

    // --- getStatsForGame ---

    @Test
    void recordMatchUpdatesGameStatsCorrectly() {
        player.recordMatch("TicTacToe", MatchResult.WIN,0);
        player.recordMatch("TicTacToe",MatchResult.LOSS,0);
        player.recordMatch("TicTacToe",MatchResult.WIN,0);
        assertEquals(1,player.getStatsForGame("TicTacToe").getLosses());
        assertEquals(2,player.getStatsForGame("TicTacToe").getWins());
    }

    @Test
    void recordMatchUpdatesGameStatsAcrossSeparateGames() {
        player.recordMatch("RPS",MatchResult.WIN,0);
        player.recordMatch("RPS",MatchResult.LOSS,0);

        player.recordMatch("TicTacToe",MatchResult.WIN,0);
        player.recordMatch("TicTacToe",MatchResult.TIE,0);
        player.recordMatch("TicTacToe",MatchResult.WIN,0);

        player.recordMatch("Connect4",MatchResult.WIN,0);
        player.recordMatch("Connect4",MatchResult.WIN,0);
        player.recordMatch("Connect4",MatchResult.WIN,0);

        assertEquals(1,player.getStatsForGame("RPS").getWins());
        assertEquals(1,player.getStatsForGame("RPS").getLosses());
        assertEquals(0,player.getStatsForGame("RPS").getTies());

        assertEquals(2,player.getStatsForGame("TicTacToe").getWins());
        assertEquals(0,player.getStatsForGame("TicTacToe").getLosses());
        assertEquals(1,player.getStatsForGame("TicTacToe").getTies());

        assertEquals(3,player.getStatsForGame("Connect4").getWins());
    }

    @Test
    void noGamesPlayed_emptyStats() {
        GameStats stats = player.getStatsForGame("RPS");
        assertNotNull(stats);
        assertEquals(0,stats.getGamesPlayed());
        assertEquals(0,stats.getLosses());
        assertEquals(0,stats.getWins());
        assertEquals(0,stats.getTies());
        assertEquals("RPS",stats.getGameType());
    }
    // --- PLAYER CREATION TESTS ---

    @Test
    void testPlayerCreation_CorrectPlayerId() {
        Player newPlayer = new Player(42);
        assertEquals(42, newPlayer.getPlayerId());
    }

    @Test
    void testPlayerCreation_DefaultValues() {
        Player newPlayer = new Player(1);
        assertEquals("", newPlayer.getUsername());
        assertEquals("", newPlayer.getPassword());
        assertEquals(Rank.BRONZE, newPlayer.getGlobalRank());
        assertEquals(0, newPlayer.getGlobalMMR());
        assertFalse(newPlayer.getStatus());
    }

    // --- USERNAME AND PASSWORD TESTS ---

    @Test
    void testUpdateUsername() {
        player.updateUsername("TestPlayer");
        assertEquals("TestPlayer", player.getUsername());
    }

    @Test
    void testUpdateUsername_Multiple() {
        player.updateUsername("FirstName");
        player.updateUsername("SecondName");
        assertEquals("SecondName", player.getUsername());
    }

    @Test
    void testUpdatePassword() {
        player.updatePassword("securePass123");
        assertEquals("securePass123", player.getPassword());
    }

    @Test
    void testSetPassword() {
        player.setPassword("newPassword");
        assertEquals("newPassword", player.getPassword());
    }

    // --- STATUS TESTS ---

    @Test
    void testSetStatus_True() {
        player.setStatus(true);
        assertTrue(player.getStatus());
    }

    @Test
    void testSetStatus_False() {
        player.setStatus(false);
        assertFalse(player.getStatus());
    }

    // --- ADDITIONAL GAME STATS TESTS ---

    @Test
    void testRecordTie() {
        player.recordMatch("TicTacToe", MatchResult.TIE, 0);
        player.recordMatch("TicTacToe", MatchResult.TIE, 0);
        assertEquals(2, player.getStatsForGame("TicTacToe").getTies());
        assertEquals(2, player.getStatsForGame("TicTacToe").getGamesPlayed());
    }

    // --- BASIC MMR TESTS ---

    @Test
    void testMMR_StartsAtZero() {
        Player newPlayer = new Player(1);
        assertEquals(0, newPlayer.getGlobalMMR());
    }

    @Test
    void testMMR_IncreasesOnWin() {
        int initialMMR = player.getGlobalMMR();
        player.recordMatch("TicTacToe", MatchResult.WIN, 0);
        assertTrue(player.getGlobalMMR() > initialMMR);
    }

    @Test
    void testMMR_DecreasesOnLoss() {
        player.setGlobalMMR(1000);
        int initialMMR = player.getGlobalMMR();
        player.recordMatch("TicTacToe", MatchResult.LOSS, 1000);
        assertTrue(player.getGlobalMMR() < initialMMR);
    }

    @Test
    void testMMR_DoesNotGoBelowZero() {
        player.setGlobalMMR(10);
        player.recordMatch("TicTacToe", MatchResult.LOSS, 1000);
        player.recordMatch("TicTacToe", MatchResult.LOSS, 1000);
        player.recordMatch("TicTacToe", MatchResult.LOSS, 1000);
        assertTrue(player.getGlobalMMR() >= 0);
    }

    @Test
    void testSetGlobalMMR() {
        player.setGlobalMMR(1500);
        assertEquals(1500, player.getGlobalMMR());
    }
}













