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

    // createInitialState() tests ------------------------
    @Test
    void initialBoardEmptyTest(){
        char[][] board = gameState.getBoard();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                assertEquals('\u0000', board[i][j],
                        i + "," + j + "should be empty");
            }
        }
    }

    @Test
    void firstPlayerIsPlayer1Test(){
        assertEquals(String.valueOf(player1.getPlayerId()), gameState.getCurrentTurnId());
    }

    @Test
    void initialWinnerIsNullTest(){
        assertNull(gameState.getWinnerId());
    }

    // applyMove() tests --------------------------
    @Test
    void applyMoveTurnSwitchesToPlayer2Test(){
        engine.applyMove("0, 0", gameState);
        // after first move (player 1's turn), should be player 2's turn next
        assertEquals(String.valueOf(player2.getPlayerId()), gameState.getCurrentTurnId());
    }

    @Test
    void applyMoveTurnSwitchesToPlayer1Test(){
        engine.applyMove("0, 0", gameState); // player 1 move
        engine.applyMove("0, 1", gameState); // player 2 move

        // should be player 1's turn again
        assertEquals(String.valueOf(player1.getPlayerId()), gameState.getCurrentTurnId());
    }

    @Test
    void applyMovePlayer1PlacesXTest(){
        engine.applyMove("0, 0", gameState); // player 1 move
        assertEquals('x', gameState.getBoard()[0][0]);
    }

    @Test
    void applyMovePlayer2PlacesOTest(){
        engine.applyMove("0, 0", gameState); // player 1 move
        engine.applyMove("0, 1", gameState); // player 2 move
        assertEquals('o', gameState.getBoard()[0][1]);
    }

    // validateMove() tests ---------------------
    @Test
    void validMoveEmptyCellTest(){
        assertTrue(engine.validateMove("0, 0", gameState));
    }

    @Test
    void invalidMoveOccupiedCellTest(){
        engine.applyMove("1, 1", gameState);
        assertFalse(engine.validateMove("1, 1", gameState));
    }

    // evaluateEnd() / checkWinner() tests -------------
    @Test
    void noWinnerEmptyGridTest(){
        assertFalse(engine.evaluateEnd(gameState));
    }

    @Test
    void player1WinsTopRow(){
        engine.applyMove("0, 0", gameState);
        engine.applyMove("2, 0", gameState); // player 2 needs to lose
        engine.applyMove("0, 1", gameState);
        engine.applyMove("2, 1", gameState); // player 2 needs to lose
        engine.applyMove("0, 2", gameState);

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals(String.valueOf(player1.getPlayerId()), engine.getWinnerId(gameState)); // player 1 should win
    }

    @Test
    void player1WinsLeftColTest(){
        engine.applyMove("0, 0", gameState); // player 1
        engine.applyMove("0, 1", gameState); // player 2
        engine.applyMove("1, 0", gameState); // player 1
        engine.applyMove("0, 2", gameState); // player 2
        engine.applyMove("2, 0", gameState); // player 1

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals(String.valueOf(player1.getPlayerId()), engine.getWinnerId(gameState)); // player 1 should win
    }

    @Test
    void player1WinsLeftToRightDiag(){
        engine.applyMove("0, 0", gameState); // player 1
        engine.applyMove("0, 1", gameState); // player 2
        engine.applyMove("1, 1", gameState); // player 1
        engine.applyMove("0, 2", gameState); // player 2
        engine.applyMove("2, 2", gameState); // player 1

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals(String.valueOf(player1.getPlayerId()), engine.getWinnerId(gameState)); // player 1 should win
    }

    @Test
    void player1WinsRightToLeftDiag(){
        engine.applyMove("2, 0", gameState); // player 1
        engine.applyMove("0, 0", gameState); // player 2
        engine.applyMove("1, 1", gameState); // player 1
        engine.applyMove("0, 1", gameState); // player 2
        engine.applyMove("0, 2", gameState); // player 1

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals(String.valueOf(player1.getPlayerId()), engine.getWinnerId(gameState)); // player 1 should win
    }

    @Test
    void player2WinsBottomRow(){
        engine.applyMove("1, 0", gameState); // player 1
        engine.applyMove("2, 0", gameState); // player 2
        engine.applyMove("0, 0", gameState); // player 1
        engine.applyMove("2, 1", gameState); // player 2
        engine.applyMove("0, 1", gameState); // player 1
        engine.applyMove("2, 2", gameState); // player 2

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals(String.valueOf(player2.getPlayerId()), engine.getWinnerId(gameState)); // player 2 should win
    }

    @Test
    void player2WinsRightColTest(){
        engine.applyMove("0, 0", gameState); // player 1
        engine.applyMove("0, 2", gameState); // player 2
        engine.applyMove("1, 0", gameState); // player 1
        engine.applyMove("1, 2", gameState); // player 2
        engine.applyMove("0, 1", gameState); // player 1
        engine.applyMove("2, 2", gameState); // player 2

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals(String.valueOf(player2.getPlayerId()), engine.getWinnerId(gameState)); // player 2 should win
    }

    @Test
    void player2WinsLeftToRightDiag(){
        engine.applyMove("1, 0", gameState); // player 1
        engine.applyMove("0, 0", gameState); // player 2
        engine.applyMove("2, 0", gameState); // player 1
        engine.applyMove("1, 1", gameState); // player 2
        engine.applyMove("0, 1", gameState); // player 1
        engine.applyMove("2, 2", gameState); // player 2

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals(String.valueOf(player2.getPlayerId()), engine.getWinnerId(gameState)); // player 2 should win
    }

    @Test
    void player2WinsRightToLeftDiag(){
        engine.applyMove("0, 0", gameState); // player 1
        engine.applyMove("2, 0", gameState); // player 2
        engine.applyMove("1, 0", gameState); // player 1
        engine.applyMove("1, 2", gameState); // player 2
        engine.applyMove("0, 1", gameState); // player 1
        engine.applyMove("0, 2", gameState); // player 2

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals(String.valueOf(player2.getPlayerId()), engine.getWinnerId(gameState)); // player 2 should win
    }

    @Test
    void tieTest1(){
        engine.applyMove("2, 0", gameState); // x
        engine.applyMove("0, 0", gameState); // o
        engine.applyMove("0, 1", gameState); // x
        engine.applyMove("1, 0", gameState); // o
        engine.applyMove("0, 1", gameState); // x
        engine.applyMove("2, 1", gameState); // o
        engine.applyMove("1, 1", gameState); // x
        engine.applyMove("0, 2", gameState); // o
        engine.applyMove("2, 2", gameState); // x
        engine.applyMove("1, 2", gameState); // o

        assertTrue(engine.evaluateEnd(gameState)); // game should end
        assertEquals("tie", engine.getWinnerId(gameState)); // id = "tie"
    }

    // getGameType() tests ---------------------------
    @Test
    void correctGameTypeTTTTest(){
        assertEquals("ttt", engine.getGameType());
    }
}
