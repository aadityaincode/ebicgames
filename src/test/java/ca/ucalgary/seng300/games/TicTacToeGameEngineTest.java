package ca.ucalgary.seng300.games;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.TTTGameEngine;
import ca.ucalgary.seng300.game.state.TTTGameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TicTacToeGameEngineTest {
    private TTTGameEngine engine;
    private TTTGameState gameState;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setup(){
        engine = new TTTGameEngine();
        player1 = new Player(1);
        player2 = new Player(2);
        gameState = (TTTGameState) engine.createInitialState(new Player[]{player1, player2});
    }

    // createInitialState() tests
    @Test
    void initialBoardEmptyTest(){}

    @Test
    void twoPlayersInGameTest(){}

    @Test
    void initialWinnerIsNullTest(){}

    @Test
    void validMoveEmptyCellTest(){}

    @Test
    void invalidMoveOccupiedCellTest(){
    }

    // applyMove() testing
    @Test
    void applyMoveTurnSwitchesToPlayer2Test(){}

    @Test
    void applyMoveTurnSwitchesToPlayer1Test(){}

    @Test
    void applyMovePlayer1PlacesOTest(){}

    @Test
    void applyMovePlayer2PlacesXTest(){}

    // validateMove() tests

// evaluateEnd() / checkWinner()

// getGameType() tests




}
