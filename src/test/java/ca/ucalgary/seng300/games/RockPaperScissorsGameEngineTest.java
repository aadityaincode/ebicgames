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
    void initialWinnerNullTest(){}

    @Test
    void initialMoveNullTest(){}

    // applyMove() tests ------------------------
    @Test
    void rockVsPaperTest(){}

    @Test
    void rockVsScissorsTest(){}

    @Test
    void paperVsRockTest(){}

    @Test
    void paperVsScissorsTest(){}

    @Test
    void scissorsVsRockTest(){}

    @Test
    void scissorsVsPaperTest(){}

    @Test
    void tieRockVsRockTest(){}

    @Test
    void tiePaperVsPaperTest(){}

    @Test
    void tieScissorsVsScissorsTest(){}


    // validateMove() tests --------------------
    @Test
    void validPossibleCombinationsTest(){
        assertTrue(engine.validateMove("Rock, Rock", gameState));
        assertTrue(engine.validateMove("Rock, Paper", gameState));
        assertTrue(engine.validateMove("Rock, Scissors", gameState));
        assertTrue(engine.validateMove("Paper, Rock", gameState));
        assertTrue(engine.validateMove("Paper, Paper", gameState));
        assertTrue(engine.validateMove("Paper, Scissors", gameState));
        assertTrue(engine.validateMove("Scissors, Rock", gameState));
        assertTrue(engine.validateMove("Scissors, Paper", gameState));
        assertTrue(engine.validateMove("Scissors, Scissors", gameState));
    }

    @Test
    void invalidNullMoveTest(){
        assertFalse(engine.validateMove(null, gameState));
    }

    @Test
    void invalidEmptyMoveTest(){
        assertFalse(engine.validateMove("", gameState));
    }

    // evaluateEnd() tests ------------------
    // note: RPS is best 2/3
    @Test
    void player1Wins(){}

    @Test
    void player2Wins(){}

    @Test
    void gameContinuesForRound3Test(){}

    @Test
    void gameContinuesAfterOneRound(){}


    // getGameType() tests --------------------
    @Test
    void correctGameTypeRPSTest() {
        assertEquals("rps", engine.getGameType());
    }
}







