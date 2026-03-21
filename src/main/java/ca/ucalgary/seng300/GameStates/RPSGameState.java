package ca.ucalgary.seng300.GameStates;

public class RPSGameState {
    private final String player1Id;
    private final String player2Id;
    private String movePlayer1;
    private String movePlayer2;
    private String winnerId;

    public RPSGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
    }
}
