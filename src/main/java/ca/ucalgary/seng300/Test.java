package ca.ucalgary.seng300;

import java.io.IOException;
import java.util.List;

public class Test {
    public static void main(String[] args) throws IOException {
        Player player1 = new Player(100020);
        player1.updateUsername("testUser1");
        PlayerDataStore playerDataStore = new PlayerDataStore();
        playerDataStore.addPlayer(player1, "PlayerDatabase.json");
        System.out.println(playerDataStore.findPlayerByPlayerId(100020, "PlayerDatabase.json"));
        playerDataStore.removePlayer(100020,  "PlayerDatabase.json");
        System.out.println(playerDataStore.findPlayerByPlayerId(100020, "PlayerDatabase.json"));
    }
}
