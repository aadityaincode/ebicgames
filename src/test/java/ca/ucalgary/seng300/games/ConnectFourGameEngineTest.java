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
        engine.applyMove(player1.getPlayerId() + ":0", gameState);
        assertEquals(1, gameState.getBoard()[5][0]);
    }

    @Test
    void playerPieceStacksTest1(){
        engine.applyMove(player1.getPlayerId() + ":0", gameState);
        engine.applyMove(player2.getPlayerId() + ":0", gameState);
        assertEquals(1, gameState.getBoard()[4][0]);
    }

    @Test
    void playerPieceStacksTest2(){
        engine.applyMove(player1.getPlayerId() + ":2", gameState);
        engine.applyMove(player2.getPlayerId() + ":2", gameState);
        engine.applyMove(player1.getPlayerId() + ":2", gameState);
        assertEquals(1, gameState.getBoard()[3][2]);
    }

    @Test
    void playerPieceStacksTest3FullStack(){
        engine.applyMove(player1.getPlayerId() + ":3", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ":3", gameState); // player 2's turn
        engine.applyMove(player1.getPlayerId() + ":3", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ":3", gameState); // player 2's turn
        engine.applyMove(player1.getPlayerId() + ":3", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ":3", gameState); // player 2's turn
        assertEquals(1, gameState.getBoard()[0][3]);
    }

    @Test
    void player1PlacesPieceTest(){
        engine.applyMove(player1.getPlayerId() + ":0", gameState);
        assertEquals(1, gameState.getBoard()[5][0]);
    }

    @Test
    void player2PlacesPieceTest(){
        engine.applyMove(player2.getPlayerId() + ":0", gameState);
        assertEquals(2, gameState.getBoard()[5][0]);
    }

    @Test
    void turnSwitchPlayer2Test(){
        engine.applyMove(player1.getPlayerId() + ":0", gameState); // player 1 turn
        assertEquals(String.valueOf(player2.getPlayerId()), gameState.getCurrentTurnId());
    }

    @Test
    void turnSwitchPlayer1Test(){
        engine.applyMove(player1.getPlayerId() + ":0", gameState); // player 1 turn
        engine.applyMove(player2.getPlayerId() + ":1", gameState); // player 2 turn
        assertEquals(String.valueOf(player1.getPlayerId()), gameState.getCurrentTurnId());
    }


    // validateMove() tests ---------------------------
    @Test
    void invalidPlayerTurnTest(){
        assertFalse(engine.validateMove(player2.getPlayerId() +":0", gameState));
        // player 2 shouldn't be allowed to play, it's player 1's turn
    }

    @Test
    void invalidMoveOverflowTest() {
        // try to place on full column
        assertFalse(engine.validateMove(player1.getPlayerId() + ":7", gameState));
    }

    @Test
    void tryToPlaceOnFullColumnTest(){
        engine.applyMove(player1.getPlayerId() + ":0", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ":0", gameState); // player 2's turn
        engine.applyMove(player1.getPlayerId() + ":0", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ":0", gameState); // player 2's turn
        engine.applyMove(player1.getPlayerId() + ":0", gameState); // player 1's turn
        engine.applyMove(player2.getPlayerId() + ":0", gameState); // player 2's turn
        assertFalse(engine.validateMove(player1.getPlayerId() + ":0", gameState));
        // should not be able to place on full column
    }

    // getGameType() test ------------------------------
    @Test
    void correctGameTypeTTTTest(){
        assertEquals("c4", engine.getGameType());
    }

    // isBoardFull() tests -----------------------------


    // checkWinner() / evaluateEnd() tests --------------------------

    // getWinnerId() tests -------------------------

    // getNextPlayerId() tests ----------------------


    // parseColumn() tests ---------------------



    // pieceToPlayerid() tests ------------------------



}
