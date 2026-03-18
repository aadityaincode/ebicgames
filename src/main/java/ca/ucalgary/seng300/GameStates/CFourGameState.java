package ca.ucalgary.seng300.GameStates;

public class CFourGameState {
    private final String player1Id;
    private final String player2Id;
    private final int[][] board;
    private String currentTurnId;
    private String winnerId;

    public CFourGameState(String player1Id, String player2Id) {
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.board = new int[6][7];
        this.currentTurnId = player1Id;
    }
}
