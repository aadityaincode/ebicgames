package ca.ucalgary.seng300.player;

import ca.ucalgary.seng300.domain.GameStats;
import ca.ucalgary.seng300.domain.MatchResult;
import ca.ucalgary.seng300.domain.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
}
