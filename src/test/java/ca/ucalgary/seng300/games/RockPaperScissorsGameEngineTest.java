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

    //
}







