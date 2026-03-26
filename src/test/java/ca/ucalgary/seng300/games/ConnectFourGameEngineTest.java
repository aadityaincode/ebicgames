package ca.ucalgary.seng300.games;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.game.engine.CFourGameEngine;
import ca.ucalgary.seng300.game.state.CFourGameState;
import org.junit.jupiter.api.BeforeEach;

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



    // applyMove() tests --------------------------------



    // validateMove() tests ---------------------------


    // getGameType() test ------------------------------


    // isBoardFull() tests -----------------------------


    // checkWinner() / evaluateEnd() tests --------------------------



    // pieceToPlayerid() tests ------------------------



}
