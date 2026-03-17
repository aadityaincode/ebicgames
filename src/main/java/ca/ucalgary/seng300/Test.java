package ca.ucalgary.seng300;

import java.io.IOException;
import java.util.List;

public class Test {
    public static void main(String[] args) throws IOException {
        PlayerDataStore playerDataStore = new PlayerDataStore();
        List<Player> players = playerDataStore.getAllPlayers("PlayerDatabase.json");
        for (Player player : players) {
            if(player.getPlayerId() == 100002){
                System.out.println(player.getUsername());
                System.out.println("Found");
            }
        }
    }
}
