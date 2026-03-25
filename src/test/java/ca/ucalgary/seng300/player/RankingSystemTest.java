package ca.ucalgary.seng300.player;

import ca.ucalgary.seng300.domain.MatchResult;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.domain.Rank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RankingSystemTest {
    private Player player;
    private Player opponent;

    @BeforeEach
    void setup() {
        player = new Player(100);
        opponent = new Player(101);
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
    void winIncreaseMMR() {
        int beforeWin = player.getGlobalMMR();
        player.recordMatch("TicTacToe", MatchResult.WIN, 0);
        assertTrue(player.getGlobalMMR() > beforeWin);
    }

    @Test
    void lossDecreaseMMR() {
        int beforeLoss = player.getGlobalMMR();
        player.recordMatch("TicTacToe", MatchResult.LOSS, 0);
        assertTrue(player.getGlobalMMR() < beforeLoss);
    }

    // test for tie changing MMR

    // --- rank changes ---


}
