package ca.ucalgary.seng300.player;

import ca.ucalgary.seng300.domain.GameStats;
import ca.ucalgary.seng300.domain.MatchResult;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.domain.Rank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RankingSystemTest {
    private Player player;

    @BeforeEach
    void setup() {
        player = new Player(100);
    }

    // --- initial state ---

    @Test
    void newPlayerStartsAt0MMR() {
        assertEquals(0,player.getGlobalMMR());
    }

    @Test
    void newPlayerStartsAtBronzeRank() {
        assertEquals(Rank.BRONZE,player.getGlobalRank());
    }

    // --- MMR ---

    @Test
    void mmrDoesntDropBelow0() {
        player.setGlobalMMR(0);
        player.recordMatch("TicTacToe",MatchResult.LOSS, 0);
        assertEquals(0, player.getGlobalMMR());
    }

    @Test
    void winIncreasesMMR() {
        int beforeWin = player.getGlobalMMR();
        player.recordMatch("TicTacToe", MatchResult.WIN, 0);
        assertTrue(player.getGlobalMMR() > beforeWin);
    }

    @Test
    void lossDecreasesMMR() {
        player.setGlobalMMR(300);
        int beforeLoss = player.getGlobalMMR();
        player.recordMatch("TicTacToe", MatchResult.LOSS, 0);
        assertTrue(player.getGlobalMMR() < beforeLoss);
    }

    @Test
    void tieChangesMMRLessThanWin() {
        Player player1 = new Player(101);
        Player player2 = new Player(102);

        player1.setGlobalMMR(0);
        player2.setGlobalMMR(0);

        player1.recordMatch("TicTacToe",MatchResult.TIE,0);
        player2.recordMatch("TicTacToe",MatchResult.WIN,0);

        assertTrue(player1.getGlobalMMR()<player2.getGlobalMMR());
    }

    @Test
    void winningAgainstHigherMMROpponentGivesMoreMMRThanBeatingLower() {
        Player player1 = new Player(101);
        Player player2 = new Player(102);
        // silver players
        player1.setGlobalMMR(300);
        player2.setGlobalMMR(300);

        player1.recordMatch("TicTacToe",MatchResult.WIN,600); // gold opponent
        player2.recordMatch("TicTacToe", MatchResult.WIN,0); // bronze opponent

        assertTrue(player1.getGlobalMMR()> player2.getGlobalMMR());
    }

    // --- rank changes ---

    @Test
    void mmr300_silver() {
        player.setGlobalMMR(300);
        player.recordMatch("TicTacToe",MatchResult.TIE,300); // to trigger updateRank() in Player
        assertEquals(Rank.SILVER, player.getGlobalRank());
    }

    @Test
    void mmr600_gold() {
        player.setGlobalMMR(600);
        player.recordMatch("TicTacToe",MatchResult.TIE,600);
        assertEquals(Rank.GOLD, player.getGlobalRank());
    }

    @Test
    void mmr1000_platinum() {
        player.setGlobalMMR(1000);
        player.recordMatch("TicTacToe",MatchResult.TIE,1000);
        assertEquals(Rank.PLATINUM, player.getGlobalRank());
    }

    @Test
    void mmr1400_diamond() {
        player.setGlobalMMR(1400);
        player.recordMatch("TicTacToe",MatchResult.TIE,1400);
        assertEquals(Rank.DIAMOND, player.getGlobalRank());
    }

    @Test
    void mmr1800_master() {
        player.setGlobalMMR(1800);
        player.recordMatch("TicTacToe",MatchResult.TIE,1800);
        assertEquals(Rank.MASTER, player.getGlobalRank());
    }

    @Test
    void mmr2300_grandmaster() {
        player.setGlobalMMR(2300);
        player.recordMatch("TicTacToe",MatchResult.TIE,2300);
        assertEquals(Rank.GRANDMASTER, player.getGlobalRank());
    }

    @Test
    void rankDecreasesWhenLossResultsInMMRBelowThreshold() {
        player.setGlobalMMR(314);
        player.recordMatch("TicTacToe",MatchResult.LOSS,300); // should drop ranking to 299 (bronze)
        assertEquals(Rank.BRONZE,player.getGlobalRank());
        assertTrue(player.getGlobalMMR() < 300);
    }

    @Test
    void rankIncreasesWhenWinResultsInMMRAboveThreshold() {
        player.setGlobalMMR(285);
        player.recordMatch("TicTacToe",MatchResult.WIN,290); // should increase ranking to 300 (silver)
        assertEquals(Rank.SILVER,player.getGlobalRank());
        assertTrue(player.getGlobalMMR() >= 300);
    }

    // --- gamestats ---

    @Test
    void recordMatchUpdatesGameStatsCorrectly() {
        player.recordMatch("TicTacToe",MatchResult.WIN,0);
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
}
