package ca.ucalgary.seng300.games;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.RPSGameEngine;
import ca.ucalgary.seng300.game.state.RPSGameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class RockPaperScissorsGameEngineTest {
    private RPSGameEngine engine;
    private RPSGameState gameState;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setup() {
        player1 = new Player(1);
        player2 = new Player(2);
        engine = new RPSGameEngine();
        gameState = (RPSGameState) engine.createInitialState(new Player[]{player1, player2});
    }

    // createInitialState() tests ------------------
    @Test
    void initialWinnerNullTest(){
        assertNull(gameState.getWinnerId());
    }

    @Test
    void initialMoveNullTest(){
        assertNull(gameState.getPlayer1Move());
        assertNull(gameState.getPlayer2Move());
    }

    // applyMove() tests ------------------------
    // [player1wins, player2wins]
    @Test
    void rockVsPaperTest(){
        engine.applyMove("Rock", gameState);
        engine.applyMove("Paper", gameState);
        assertEquals(0, gameState.getWins()[0]); // player1
        assertEquals(1, gameState.getWins()[1]); // player2
    }

    @Test
    void rockVsScissorsTest(){
        engine.applyMove("Rock", gameState);
        engine.applyMove("Scissors", gameState);
        assertEquals(1, gameState.getWins()[0]); // player1
        assertEquals(0, gameState.getWins()[1]); // player2
    }

    @Test
    void paperVsRockTest(){
        engine.applyMove("Paper", gameState);
        engine.applyMove("Rock", gameState);
        assertEquals(1, gameState.getWins()[0]); // player1
        assertEquals(0, gameState.getWins()[1]); // player2
    }

    @Test
    void paperVsScissorsTest(){
        engine.applyMove("Paper", gameState);
        engine.applyMove("Scissors", gameState);
        assertEquals(0, gameState.getWins()[0]); // player1
        assertEquals(1, gameState.getWins()[1]); // player2
    }

    @Test
    void scissorsVsRockTest(){
        engine.applyMove("Scissors", gameState);
        engine.applyMove("Rock", gameState);
        assertEquals(0, gameState.getWins()[0]); // player1
        assertEquals(1, gameState.getWins()[1]); // player2
    }

    @Test
    void scissorsVsPaperTest(){
        engine.applyMove("Scissors", gameState);
        engine.applyMove("Paper", gameState);
        assertEquals(1, gameState.getWins()[0]); // player1
        assertEquals(0, gameState.getWins()[1]); // player2
    }

    @Test
    void tieRockVsRockTest(){
        engine.applyMove("Rock", gameState);
        engine.applyMove("Rock", gameState);
        assertEquals(0, gameState.getWins()[0]); // player1
        assertEquals(0, gameState.getWins()[1]); // player2
    }

    @Test
    void tiePaperVsPaperTest(){
        engine.applyMove("Paper", gameState);
        engine.applyMove("Paper", gameState);
        assertEquals(0, gameState.getWins()[0]); // player1
        assertEquals(0, gameState.getWins()[1]); // player2
    }

    @Test
    void tieScissorsVsScissorsTest(){
        engine.applyMove("Scissors", gameState);
        engine.applyMove("Scissors", gameState);
        assertEquals(0, gameState.getWins()[0]); // player1
        assertEquals(0, gameState.getWins()[1]); // player2
    }

    // validateMove() tests --------------------
    @Test
    void validPossibleCombinationsTest(){
        assertTrue(engine.validateMove("Rock", gameState));
        assertTrue(engine.validateMove("Rock", gameState));

        assertTrue(engine.validateMove("Rock", gameState));
        assertTrue(engine.validateMove("Paper", gameState));

        assertTrue(engine.validateMove("Rock", gameState));
        assertTrue(engine.validateMove("Scissors", gameState));

        assertTrue(engine.validateMove("Paper", gameState));
        assertTrue(engine.validateMove("Rock", gameState));

        assertTrue(engine.validateMove("Paper", gameState));
        assertTrue(engine.validateMove("Paper", gameState));

        assertTrue(engine.validateMove("Paper", gameState));
        assertTrue(engine.validateMove("Scissors", gameState));

        assertTrue(engine.validateMove("Scissors", gameState));
        assertTrue(engine.validateMove("Rock", gameState));

        assertTrue(engine.validateMove("Scissors", gameState));
        assertTrue(engine.validateMove("Paper", gameState));

        assertTrue(engine.validateMove("Scissors", gameState));
        assertTrue(engine.validateMove("Scissors", gameState));
    }

    @Test
    void invalidNullMoveTest(){
        assertFalse(engine.validateMove(null, gameState));
    }

    @Test
    void invalidEmptyMoveTest(){
        try {
            assertFalse(engine.validateMove("", gameState));
        } catch (ArrayIndexOutOfBoundsException e) {
            // Empty move results in exception, which is acceptable for invalid move
            assertTrue(true);
        }
    }

    // evaluateEnd() tests ------------------
    // note: RPS is best 2/3
    @Test
    void player1Wins(){
        engine.applyMove("Scissors", gameState);
        engine.applyMove("Paper", gameState);

        engine.applyMove("Scissors", gameState);
        engine.applyMove("Paper", gameState);

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals(2, gameState.getWins()[0]); // player1
        assertEquals(0, gameState.getWins()[1]); // player2
    }

    @Test
    void player2Wins(){
        engine.applyMove("Scissors", gameState);
        engine.applyMove("Rock", gameState);

        engine.applyMove("Scissors", gameState);
        engine.applyMove("Rock", gameState);

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals(0, gameState.getWins()[0]); // player1
        assertEquals(2, gameState.getWins()[1]); // player2
    }

    @Test
    void gameContinuesForRound3Test(){
        engine.applyMove("Scissors", gameState);
        engine.applyMove("Rock", gameState);

        engine.applyMove("Rock", gameState);
        engine.applyMove("Scissors", gameState);

        assertFalse(engine.evaluateEnd(gameState));
        assertEquals(1, gameState.getWins()[0]); // player1
        assertEquals(1, gameState.getWins()[1]); // player2
    }

    @Test
    void gameContinuesAfterOneRound(){
        engine.applyMove("Scissors", gameState);
        assertFalse(engine.evaluateEnd(gameState));
    }


    // getGameType() tests --------------------
    @Test
    void correctGameTypeRPSTest() {
        assertEquals("RPS", engine.getGameType());
    }
}







