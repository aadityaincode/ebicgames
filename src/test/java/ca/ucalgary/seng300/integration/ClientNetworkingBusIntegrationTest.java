package ca.ucalgary.seng300.integration;
import ca.ucalgary.seng300.NetworkingBusses.ClientNetworkingBus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// NOTE: To run these tests, make sure to run ServerApp.java first
// these tests use the players we've been using to test so far (p & u)
// CORE RESPONSIBILITIES of NetworkingBus that are covered roughly in testing:
// authenticate, joinQueue&getSessionId, submitMove, getState, getCurrentTurn, getWinnerId, sendChat/getChat

@Tag("integration")
public class ClientNetworkingBusIntegrationTest {

    static ClientNetworkingBus bus = new ClientNetworkingBus();
    static String sessionID;

    @BeforeAll
    static void setupSession() throws Exception {
        bus.authenticate("u", "password");
        bus.authenticate("p", "password");
        bus.JoinQueue(101, "Connect4");
        bus.JoinQueue(102, "Connect4");
        Thread.sleep(1000);
        sessionID = bus.GetSessionID(101);
        //System.out.println("Session ID: '" + sessionID + "'");
    }

    @Test
    public void authenticateTest() throws Exception{
        assertTrue(bus.authenticate("u", "p"));
    }

    @Test
    public void JoinQueueGetSessionIDTest() throws Exception{
        // session ID should not be empty (0)
        assertFalse(sessionID.isEmpty());
        assertNotEquals("0", sessionID);
    }

    @Test
    public void submitMoveGetStateTest() throws Exception{
        String initState = bus.GetState(sessionID);
        bus.SubmitMove(sessionID, 101, "101,0");
        String postState = bus.GetState(sessionID);
        assertNotEquals(initState, postState); // state should have changed
    }

    @Test
    public void getCurrentTurnTest() throws Exception{
        String turn = bus.GetCurrentTurn(sessionID);
        assertTrue(turn.equals("101") || turn.equals("102")); // two players, turn should be one of their IDs
    }

    @Test
    public void getWinnerIDTest() throws Exception{
        // winner should not be one of the players yet
        String currentWinner = bus.GetWinnerID(sessionID);
        assertNotEquals("101", currentWinner);
        assertNotEquals("102", currentWinner);

        // can also ensure simply no winner yet
        String winner = bus.GetWinnerID(sessionID);
        assertTrue(winner == null || winner.isEmpty());
    }

    @Test
    public void sendReceiveChatTest() throws Exception{
        bus.SendChatMessage(sessionID, 101, "hello"); // use 101 instead of 1
        String sentMessage = bus.GetChatMessages(sessionID);
        //System.out.println("Messages returned: " + sentMessage);
        assertTrue(sentMessage.contains("hello"));
    }
}
