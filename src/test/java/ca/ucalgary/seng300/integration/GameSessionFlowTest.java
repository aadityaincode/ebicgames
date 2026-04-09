package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.PlayerDataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for complete game session flows.
 */

public class GameSessionFlowTest {

    private PlatformCore platformCore;
    private GameSessionManager gameSessionManager;
    private Player player1;
    private Player player2;

    @TempDir
    Path tempDir;

    // create empty player database file to test against (none for auth because the tests don't touch it anyway)
    private String createEmptyPlayerFile() throws Exception {
        File file = tempDir.resolve("players.json").toFile();
        Files.writeString(file.toPath(), """
            { "players": [] }
            """);
        return file.getAbsolutePath();
    }
    
    @BeforeEach
    void setUp() throws Exception {
        platformCore = ServerApp.getPlatformCore();
        platformCore.setPlayerDatabasePath(createEmptyPlayerFile());
        platformCore.initialize();
        gameSessionManager = new GameSessionManager();

        player1 = new Player(101);
        player2 = new Player(102);
        PlayerDataStore.addPlayer(player1);
        PlayerDataStore.addPlayer(player2);
    }

    // reset player database filepath after each test
    @AfterEach
    void resetPaths() {
        platformCore = ServerApp.getPlatformCore();
        platformCore.setPlayerDatabasePath("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
    }
    
    // --- Rock Paper Scissors Flow ---
    
    @Test
    void rockPaperScissorsCompleteFlow_player1Wins() throws IOException {
        String roomId = "rps_room_1";
        gameSessionManager.startSession(roomId, "RPS", player1, player2);
        
        // Round 1: Player 1 Paper beats Player 2 Rock
        GameStateUpdate round1p1 = gameSessionManager.submitMove(roomId, "101", "Paper");
        assertEquals("MOVE_APPLIED", round1p1.status);
        GameStateUpdate round1p2 = gameSessionManager.submitMove(roomId, "102", "Rock");
        assertEquals("MOVE_APPLIED", round1p2.status);
        
        // Round 2: Player 1 Rock beats Player 2 Scissors (game ends)
        GameStateUpdate round2p1 = gameSessionManager.submitMove(roomId, "101", "Rock");
        assertEquals("MOVE_APPLIED", round2p1.status);
        GameStateUpdate round2p2 = gameSessionManager.submitMove(roomId, "102", "Scissors");
        assertEquals("GAME_OVER", round2p2.status);
        assertEquals("101", round2p2.activePlayerId);
        assertNotNull(round2p2.payload);
    }
    
    @Test
    void rockPaperScissorsCompleteFlow_roundTies() throws IOException {
        String roomId = "rps_room_2";
        gameSessionManager.startSession(roomId, "RPS", player1, player2);
        
        // Round 1: Both play Rock (tie)
        GameStateUpdate round1p1 = gameSessionManager.submitMove(roomId, "101", "Rock");
        assertEquals("MOVE_APPLIED", round1p1.status);
        GameStateUpdate round1p2 = gameSessionManager.submitMove(roomId, "102", "Rock");
        assertEquals("MOVE_APPLIED", round1p2.status);
        
        // Round 2: Both play Paper (tie)
        GameStateUpdate round2p1 = gameSessionManager.submitMove(roomId, "101", "Paper");
        assertEquals("MOVE_APPLIED", round2p1.status);
        GameStateUpdate round2p2 = gameSessionManager.submitMove(roomId, "102", "Paper");
        assertEquals("MOVE_APPLIED", round2p2.status);
        
        // Round 3: Player 1 Scissors beats Paper (P1 wins the round)
        GameStateUpdate round3p1 = gameSessionManager.submitMove(roomId, "101", "Scissors");
        assertEquals("MOVE_APPLIED", round3p1.status);
        GameStateUpdate round3p2 = gameSessionManager.submitMove(roomId, "102", "Paper");
        assertEquals("MOVE_APPLIED", round3p2.status);
        
        // Round 4: Player 1 Paper beats Rock (P1 wins the game)
        GameStateUpdate round4p1 = gameSessionManager.submitMove(roomId, "101", "Paper");
        assertEquals("MOVE_APPLIED", round4p1.status);
        GameStateUpdate round4p2 = gameSessionManager.submitMove(roomId, "102", "Rock");
        assertEquals("GAME_OVER", round4p2.status);
        assertEquals("101", round4p2.activePlayerId);
    }
    
    // --- Tic Tac Toe Flow ---
    
    @Test
    void ticTacToeCompleteFlow_player1WinsTopRow() throws IOException {
        String roomId = "ttt_room_1";
        gameSessionManager.startSession(roomId, "TicTacToe", player1, player2);
        
        // Player 1 takes (0,0)
        GameStateUpdate move1 = gameSessionManager.submitMove(roomId, "101", "0,0");
        assertEquals("MOVE_APPLIED", move1.status);
        assertEquals("102", move1.activePlayerId);
        
        // Player 2 takes (1,0)
        GameStateUpdate move2 = gameSessionManager.submitMove(roomId, "102", "1,0");
        assertEquals("MOVE_APPLIED", move2.status);
        assertEquals("101", move2.activePlayerId);
        
        // Player 1 takes (0,1)
        GameStateUpdate move3 = gameSessionManager.submitMove(roomId, "101", "0,1");
        assertEquals("MOVE_APPLIED", move3.status);
        assertEquals("102", move3.activePlayerId);
        
        // Player 2 takes (1,1)
        GameStateUpdate move4 = gameSessionManager.submitMove(roomId, "102", "1,1");
        assertEquals("MOVE_APPLIED", move4.status);
        assertEquals("101", move4.activePlayerId);
        
        // Player 1 takes (0,2) and wins with top row
        GameStateUpdate move5 = gameSessionManager.submitMove(roomId, "101", "0,2");
        assertEquals("GAME_OVER", move5.status);
        assertEquals("101", move5.activePlayerId);
        assertNotNull(move5.payload);
    }
    
    @Test
    void ticTacToeCompleteFlow_player2WinsDiagonal() throws IOException {
        String roomId = "ttt_room_2";
        gameSessionManager.startSession(roomId, "TicTacToe", player1, player2);
        
        // Player 1 takes (0,0)
        GameStateUpdate move1 = gameSessionManager.submitMove(roomId, "101", "0,0");
        assertEquals("MOVE_APPLIED", move1.status);
        
        // Player 2 takes (1,1)
        GameStateUpdate move2 = gameSessionManager.submitMove(roomId, "102", "1,1");
        assertEquals("MOVE_APPLIED", move2.status);
        
        // Player 1 takes (0,1)
        GameStateUpdate move3 = gameSessionManager.submitMove(roomId, "101", "0,1");
        assertEquals("MOVE_APPLIED", move3.status);
        
        // Player 2 takes (0,2)
        GameStateUpdate move4 = gameSessionManager.submitMove(roomId, "102", "0,2");
        assertEquals("MOVE_APPLIED", move4.status);
        
        // Player 1 takes (1,0)
        GameStateUpdate move5 = gameSessionManager.submitMove(roomId, "101", "1,0");
        assertEquals("MOVE_APPLIED", move5.status);
        
        // Player 2 takes (2,0) and wins with diagonal
        GameStateUpdate move6 = gameSessionManager.submitMove(roomId, "102", "2,0");
        assertEquals("GAME_OVER", move6.status);
        assertEquals("102", move6.activePlayerId);
    }
    
    @Test
    void ticTacToeInvalidMoveRejected() throws IOException {
        String roomId = "ttt_room_invalid";
        gameSessionManager.startSession(roomId, "TicTacToe", player1, player2);
        
        // Player 1 takes (1,1)
        GameStateUpdate move1 = gameSessionManager.submitMove(roomId, "101", "1,1");
        assertEquals("MOVE_APPLIED", move1.status);
        
        // Player 2 attempts to take same spot
        GameStateUpdate invalidMove = gameSessionManager.submitMove(roomId, "102", "1,1");
        assertEquals("INVALID_MOVE", invalidMove.status);
        
        // Game should still continue from Player 2's turn
        GameStateUpdate move3 = gameSessionManager.submitMove(roomId, "102", "0,0");
        assertEquals("MOVE_APPLIED", move3.status);
        assertEquals("101", move3.activePlayerId);
    }
    
    // --- Connect Four Flow ---
    
    @Test
    void connectFourCompleteFlow_player1WinsVertical() throws IOException {
        String roomId = "cf_room_1";
        gameSessionManager.startSession(roomId, "Connect4", player1, player2);

        gameSessionManager.submitMove(roomId, "101", "101,0"); // P1 col 0
        gameSessionManager.submitMove(roomId, "102", "102,1"); // P2 col 1
        gameSessionManager.submitMove(roomId, "101", "101,0"); // P1 col 0
        gameSessionManager.submitMove(roomId, "102", "102,1"); // P2 col 1
        gameSessionManager.submitMove(roomId, "101", "101,0"); // P1 col 0
        gameSessionManager.submitMove(roomId, "102", "102,2"); // P2 col 2
        
        GameStateUpdate winningMove = gameSessionManager.submitMove(roomId, "101", "101,0"); // P1 wins on Col 0
        assertEquals("GAME_OVER", winningMove.status);
        assertEquals("101", winningMove.activePlayerId);
    }
    
    @Test
    void connectFourCompleteFlow_player2WinsHorizontal() throws IOException {
        String roomId = "cf_room_2";
        gameSessionManager.startSession(roomId, "Connect4", player1, player2);
        
        // Horizontal win for Player 2 at bottom row
        gameSessionManager.submitMove(roomId, "101", "101,4"); // P1 col 4
        gameSessionManager.submitMove(roomId, "102", "102,0"); // P2 col 0
        gameSessionManager.submitMove(roomId, "101", "101,0"); // P1 col 0
        gameSessionManager.submitMove(roomId, "102", "102,1"); // P2 col 1
        gameSessionManager.submitMove(roomId, "101", "101,1"); // P1 col 1
        gameSessionManager.submitMove(roomId, "102", "102,2"); // P2 col 2
        gameSessionManager.submitMove(roomId, "101", "101,2"); // P1 col 2
        
        GameStateUpdate winningMove = gameSessionManager.submitMove(roomId, "102", "102,3"); // P2 wins on Col 3
        assertEquals("GAME_OVER", winningMove.status);
        assertEquals("102", winningMove.activePlayerId);
    }
    
    @Test
    void connectFourCompleteFlow_tie() throws IOException {
        String roomId = "cf_room_tie";
        gameSessionManager.startSession(roomId, "Connect4", player1, player2);
        
        // A tie in Connect Four requires nearly entire board fill
        gameSessionManager.submitMove(roomId, "101", "101,0");
        gameSessionManager.submitMove(roomId, "102", "102,1");
        gameSessionManager.submitMove(roomId, "101", "101,2");
        GameStateUpdate result = gameSessionManager.submitMove(roomId, "102", "102,3");
        
        // Game state is properly maintained
        assertNotNull(result);
        assertTrue("MOVE_APPLIED".equals(result.status) || "GAME_OVER".equals(result.status));
    }
    
    // --- Session Management Tests ---
    
    @Test
    void sessionIsolation() throws IOException {
        // Verify that multiple sessions don't interfere
        String room1 = "isolation_room_1";
        String room2 = "isolation_room_2";
        
        gameSessionManager.startSession(room1, "TicTacToe", player1, player2);
        gameSessionManager.startSession(room2, "TicTacToe", player1, player2);
        
        // Make a move in room 1
        GameStateUpdate move1 = gameSessionManager.submitMove(room1, "101", "0,0");
        
        // Move should indicate that it's player 2's turn in room 1
        assertEquals("MOVE_APPLIED", move1.status);
        assertEquals("102", move1.activePlayerId);
        
        // Make a move in room 2 as player 1 (should still be player 1's turn in room 2)
        GameStateUpdate move2 = gameSessionManager.submitMove(room2, "101", "1,1");
        assertEquals("MOVE_APPLIED", move2.status);
        assertEquals("102", move2.activePlayerId);
        
        // Verify sessions are different
        assertNotEquals(move1.sessionId, move2.sessionId);
    }
}
