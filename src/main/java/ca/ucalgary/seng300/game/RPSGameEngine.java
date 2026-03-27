package ca.ucalgary.seng300.game;

import ca.ucalgary.seng300.domain.GameStateUpdate;
import ca.ucalgary.seng300.domain.MatchResult;
import ca.ucalgary.seng300.domain.Player;

import java.util.ArrayList;

public class RPSGameEngine implements GameEngine {
    private String sessionId;
    private ArrayList<Player> players;

    // Constructor
    public RPSGameEngine(String sessionId, ArrayList<Player> players) {
        this.sessionId = sessionId;
        this.players = players;
    }

    // Get session ID
    @Override
    public String getSessionId() {return sessionId;}

    // Get players playing the game
    @Override
    public ArrayList<Player> getPlayers() {return players;}



    // Player makes a move
    @Override
    public GameStateUpdate submitMove(int playerId, String move) {
        // NOTE: moves will appear in the format: "Rock,Scissors"
        // Separate using comma and break into array
        // Determine winner by checking moves
        // newState object will contain the winner's ID and the MatchResult enum value

        if (move != null) {
            GameStateUpdate newState = new GameStateUpdate(null, sessionId, null, "Player makes a move");
            String[] playerMoves = move.split(",");
            String player1Move = playerMoves[0];
            String player2Move = playerMoves[1];

            // Determine winning outcome
            if (player1Move.equals(player2Move)) {
                newState.eventObject = MatchResult.TIE;
            }
            else if (player1Move.equals("Rock") && player2Move.equals("Scissors") || player1Move.equals("Paper") && player2Move.equals("Rock") || player1Move.equals("Scissors") && player2Move.equals("Paper")) {
                newState.eventObject = MatchResult.WIN;
                newState.eventPlayerId = String.valueOf(players.get(0).playerId); // Get ID of the first player "Player 1"
            }
            else if (player2Move.equals("Rock") && player1Move.equals("Scissors") || player2Move.equals("Paper") && player1Move.equals("Rock") || player2Move.equals("Scissors") && player1Move.equals("Paper")) {
                newState.eventObject = MatchResult.WIN;
                newState.eventPlayerId = String.valueOf(players.get(1).playerId); // Get ID of the second player "Player 2"
            }
            else {
                return null; // Invalid set of moves
            }
            return newState;
        }
        return null;
    }
}