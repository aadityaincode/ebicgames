package ca.ucalgary.seng300.service;

import ca.ucalgary.seng300.domain.Player;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;

/***
 * Leaderboard class for handling Player wins and getting top scoring players
 * @author vipulasundar
 * @version 1.1
 */
public class Leaderboard{

    /**
     * Method for updating player standings
     * @param playerID the ID of the player object
     */
    public void updatePlayer(int playerID){
        //update player standings in leaderboard
        //without writing to database?
    }

    /**
     * Method for finding top ranking players
     * @return top ten highest ranked players by MMR
     */
    public static ObservableList<Player> getTopPlayersByRank(){
        try {
            ArrayList<Player> playerList = PlayerDataStore.getAllPlayers();
            playerList.sort((player1, player2) -> {
                int MMR1 = player1.getGlobalMMR();
                int MMR2 = player2.getGlobalMMR();
                return Integer.compare(MMR2, MMR1); // Sort in descending order
            });
            // Remove "shadow player" from leaderboard (AI player object)
            for (Player player : playerList) {
                if (player.getPlayerId() == 0) {
                    playerList.remove(player); break;
                }
            }
            return(FXCollections.observableArrayList(playerList));
        }
        catch (IOException e){
            return null;
        }
    }
}
