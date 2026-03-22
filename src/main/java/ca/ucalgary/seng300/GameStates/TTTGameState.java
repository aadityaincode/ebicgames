package ca.ucalgary.seng300.GameStates;

public class TTTGameState {
    private final String player1Id;
    private final String player2Id;
    private final char[][] board;
    private String currentTurnId;
    private String winnerId;

    public TTTGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.board = new char[3][3];
        this.currentTurnId = player1Id;
    }
}
