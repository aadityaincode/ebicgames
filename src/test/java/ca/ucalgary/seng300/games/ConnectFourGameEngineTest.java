package ca.ucalgary.seng300.games;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.CFourGameEngine;
import ca.ucalgary.seng300.game.state.CFourGameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConnectFourGameEngineTest {
    private CFourGameEngine engine;
    private CFourGameState gameState;

    private Player player1;
    private Player player2;

    @BeforeEach
    void setup(){
        engine = new CFourGameEngine();
        player1 = new Player(1);
        player2 = new Player(2);
        gameState = (CFourGameState) engine.createInitialState(new Player[]{player1, player2});
    }

    // createInitialState() tests  ----------------------
    @Test
    void initialWinnerNullTest(){
        assertNull(gameState.getWinnerId());
        // initial winner should be null
    }

    @Test
    void initialBoardIsEmptyTest(){
        int[][] board = gameState.getBoard();
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                assertEquals(0, board[i][j]); // each place on board should = 0 (p1=1 p2=2)
            }
        }
    }


    // applyMove() tests --------------------------------
    // piece 1 = player 1
    // piece 2 = player 2
    // board is 6 x 7
    @Test
    void playerPlacesPieceToBottomTest(){
        // piece should go to bottom
        // column 0, to bottom row should be 5
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        assertEquals(1, gameState.getBoard()[5][0]);
    }

    @Test
    void playerPieceStacksTest1(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",0", gameState);
        assertEquals(2, gameState.getBoard()[4][0]);
    }

    @Test
    void playerPieceStacksTest2(){
        engine.applyMove(player1.getPlayerId() + ",2", gameState);
        engine.applyMove(player2.getPlayerId() + ",2", gameState);
        engine.applyMove(player1.getPlayerId() + ",2", gameState);
        assertEquals(1, gameState.getBoard()[3][2]);
    }

    @Test
    void playerPieceStacksTest3FullStack(){
        engine.applyMove(player1.getPlayerId() + ",3", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // player 2's turn
        engine.applyMove(player1.getPlayerId() + ",3", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // player 2's turn
        engine.applyMove(player1.getPlayerId() + ",3", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // player 2's turn
        assertEquals(2, gameState.getBoard()[0][3]);
    }

    @Test
    void player1PlacesPieceTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        assertEquals(1, gameState.getBoard()[5][0]);
    }

    @Test
    void player2PlacesPieceTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",1", gameState);
        assertEquals(2, gameState.getBoard()[5][1]);
    }

    @Test
    void turnSwitchPlayer2Test(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState); // player 1 turn
        assertEquals(String.valueOf(player2.getPlayerId()), gameState.getCurrentTurnId());
    }

    @Test
    void turnSwitchPlayer1Test(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState); // player 1 turn
        engine.applyMove(player2.getPlayerId() + ",1", gameState); // player 2 turn
        assertEquals(String.valueOf(player1.getPlayerId()), gameState.getCurrentTurnId());
    }


    // validateMove() tests ---------------------------
    @Test
    void invalidPlayerTurnTest(){
        assertFalse(engine.validateMove(player2.getPlayerId() +",0", gameState));
        // player 2 shouldn't be allowed to play, it's player 1's turn
    }

    @Test
    void invalidMoveOverflowTest() {
        // try to place on full column
        assertFalse(engine.validateMove(player1.getPlayerId() + ",7", gameState));
    }

    @Test
    void tryToPlaceOnFullColumnTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ",0", gameState); // player 2's turn
        engine.applyMove(player1.getPlayerId() + ",0", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ",0", gameState); // player 2's turn
        engine.applyMove(player1.getPlayerId() + ",0", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ",0", gameState); // player 2's turn
        assertFalse(engine.validateMove(player1.getPlayerId() + ",0", gameState));
        // should not be able to place on full column
    }

    @Test
    void validateMoveNullTest(){
        assertFalse(engine.validateMove(null, gameState));
    }

    @Test
    void validateMoveMalformedStringTest(){
        assertFalse(engine.validateMove("blahblah", gameState));
    }

    @Test
    void validateMoveValidTest(){
        assertTrue(engine.validateMove(player1.getPlayerId() + ",3", gameState));
    }

    // getGameType() test ------------------------------
    @Test
    void correctGameTypeC4Test(){
        assertEquals("Connect4", engine.getGameType());
    }

    // checkWinner() / evaluateEnd() tests --------------------------
    @Test
    void player1WinsHorizontalTest(){
        // wins bottom horizontal cols 0-3
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",6", gameState);
        engine.applyMove(player1.getPlayerId() + ",1", gameState);
        engine.applyMove(player2.getPlayerId() + ",6", gameState);
        engine.applyMove(player1.getPlayerId() + ",2", gameState);
        engine.applyMove(player2.getPlayerId() + ",6", gameState);
        engine.applyMove(player1.getPlayerId() + ",3", gameState);

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals(String.valueOf(player1.getPlayerId()), engine.getWinnerId(gameState));
    }

    @Test
    void player2WinsHorizontalTest(){
        // wins bottom row cols 2-5
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",2", gameState);
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",3", gameState);
        engine.applyMove(player1.getPlayerId() + ",1", gameState);
        engine.applyMove(player2.getPlayerId() + ",4", gameState);
        engine.applyMove(player1.getPlayerId() + ",1", gameState);
        engine.applyMove(player2.getPlayerId() + ",5", gameState);

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals(String.valueOf(player2.getPlayerId()), engine.getWinnerId(gameState));
    }

    @Test
    void player1WinsVerticalTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",6", gameState);
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",5", gameState);
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",4", gameState);
        engine.applyMove(player1.getPlayerId() + ",0", gameState);

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals(String.valueOf(player1.getPlayerId()), engine.getWinnerId(gameState));
    }

    @Test
    void player2WinsVerticalTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState); // P1 [5,0]
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // P2 [5,3]
        engine.applyMove(player1.getPlayerId() + ",1", gameState); // P1 [5,1]
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // P2 [4,3]
        engine.applyMove(player1.getPlayerId() + ",2", gameState); // P1 [5,2]
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // P2 [3,3]
        engine.applyMove(player1.getPlayerId() + ",4", gameState); // P1 [5,4]
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // P2 [2,3]

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals(String.valueOf(player2.getPlayerId()), engine.getWinnerId(gameState));
    }

    @Test
    void player1WinsDiagTest(){
        engine.applyMove(player1.getPlayerId() + ",4", gameState);
        engine.applyMove(player2.getPlayerId() + ",3", gameState);
        engine.applyMove(player1.getPlayerId() + ",3", gameState);
        engine.applyMove(player2.getPlayerId() + ",2", gameState);
        engine.applyMove(player1.getPlayerId() + ",2", gameState);
        engine.applyMove(player2.getPlayerId() + ",1", gameState);
        engine.applyMove(player1.getPlayerId() + ",2", gameState);
        engine.applyMove(player2.getPlayerId() + ",1", gameState);
        engine.applyMove(player1.getPlayerId() + ",1", gameState);
        engine.applyMove(player2.getPlayerId() + ",6", gameState);
        engine.applyMove(player1.getPlayerId() + ",1", gameState);

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals(String.valueOf(player1.getPlayerId()), engine.getWinnerId(gameState));
    }

    @Test
    void player2WinsDiagTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState); // P1 [5,0]
        engine.applyMove(player2.getPlayerId() + ",2", gameState); // P2 [5,2]
        engine.applyMove(player1.getPlayerId() + ",1", gameState); // P1 [5,1]
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // P2 [5,3]
        engine.applyMove(player1.getPlayerId() + ",4", gameState); // P1 [5,4]
        engine.applyMove(player2.getPlayerId() + ",3", gameState); // P2 [4,3]
        engine.applyMove(player1.getPlayerId() + ",4", gameState); // P1 [4,4]
        engine.applyMove(player2.getPlayerId() + ",5", gameState); // P2 [5,5]
        engine.applyMove(player1.getPlayerId() + ",5", gameState); // P1 [4,5]
        engine.applyMove(player2.getPlayerId() + ",4", gameState); // P2 [3,4]
        engine.applyMove(player1.getPlayerId() + ",6", gameState); // P1 [5,6]
        engine.applyMove(player2.getPlayerId() + ",5", gameState); // P2 [3,5]
        engine.applyMove(player1.getPlayerId() + ",6", gameState); // P1 [4,6]
        engine.applyMove(player2.getPlayerId() + ",5", gameState); // P2 [2,5] diagonal win

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals(String.valueOf(player2.getPlayerId()), engine.getWinnerId(gameState));
    }

    @Test
    void evaluateEndReturnsFalseMidGameTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",1", gameState);
        assertFalse(engine.evaluateEnd(gameState)); // game should not be over yet
    }

    @Test
    void gameEndsInTieTest(){
        engine.applyMove(player1.getPlayerId() + ",1", gameState);
        engine.applyMove(player2.getPlayerId() + ",3", gameState);
        engine.applyMove(player1.getPlayerId() + ",3", gameState);
        engine.applyMove(player2.getPlayerId() + ",2", gameState);
        engine.applyMove(player1.getPlayerId() + ",6", gameState);
        engine.applyMove(player2.getPlayerId() + ",5", gameState);
        engine.applyMove(player1.getPlayerId() + ",4", gameState);
        engine.applyMove(player2.getPlayerId() + ",2", gameState);
        engine.applyMove(player1.getPlayerId() + ",1", gameState);
        engine.applyMove(player2.getPlayerId() + ",2", gameState);
        engine.applyMove(player1.getPlayerId() + ",4", gameState);
        engine.applyMove(player2.getPlayerId() + ",3", gameState);
        engine.applyMove(player1.getPlayerId() + ",3", gameState);
        engine.applyMove(player2.getPlayerId() + ",6", gameState);
        engine.applyMove(player1.getPlayerId() + ",6", gameState);
        engine.applyMove(player2.getPlayerId() + ",4", gameState);
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",0", gameState);
        engine.applyMove(player1.getPlayerId() + ",2", gameState);
        engine.applyMove(player2.getPlayerId() + ",6", gameState);
        engine.applyMove(player1.getPlayerId() + ",4", gameState);
        engine.applyMove(player2.getPlayerId() + ",0", gameState);
        engine.applyMove(player1.getPlayerId() + ",6", gameState);
        engine.applyMove(player2.getPlayerId() + ",5", gameState);
        engine.applyMove(player1.getPlayerId() + ",3", gameState);
        engine.applyMove(player2.getPlayerId() + ",4", gameState);
        engine.applyMove(player1.getPlayerId() + ",3", gameState);
        engine.applyMove(player2.getPlayerId() + ",6", gameState);
        engine.applyMove(player1.getPlayerId() + ",2", gameState);
        engine.applyMove(player2.getPlayerId() + ",2", gameState);
        engine.applyMove(player1.getPlayerId() + ",5", gameState);
        engine.applyMove(player2.getPlayerId() + ",0", gameState);
        engine.applyMove(player1.getPlayerId() + ",1", gameState);
        engine.applyMove(player2.getPlayerId() + ",5", gameState);
        engine.applyMove(player1.getPlayerId() + ",5", gameState);
        engine.applyMove(player2.getPlayerId() + ",5", gameState);
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",1", gameState);
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",1", gameState);
        engine.applyMove(player1.getPlayerId() + ",1", gameState);
        engine.applyMove(player2.getPlayerId() + ",4", gameState);

        assertTrue(engine.evaluateEnd(gameState));
        assertEquals("TIE", engine.getWinnerId(gameState));
    }

    // getNextPlayerId tests --------------------------
    @Test
    void getNextPlayerIdIsP2AfterP1MovesTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        assertEquals(String.valueOf(player2.getPlayerId()), engine.getNextPlayerId(gameState));
    }

    @Test
    void getNextPlayerIdIsP1AfterP2MovesTest(){
        engine.applyMove(player1.getPlayerId() + ",0", gameState);
        engine.applyMove(player2.getPlayerId() + ",1", gameState);
        assertEquals(String.valueOf(player1.getPlayerId()), engine.getNextPlayerId(gameState));
    }
}
