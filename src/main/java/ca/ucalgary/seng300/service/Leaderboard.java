package ca.ucalgary.seng300.service;

import ca.ucalgary.seng300.domain.Player;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Leaderboard class for handling player wins and getting top scoring players
 * Generates a list based on global MMR
 * @version 1.1
 */

public class Leaderboard{
    /**
     * Method for finding top ranking players based on global MMR
     * @return top ten highest ranked players by MMR
     */
    public static ObservableList<Player> getTopPlayersByRank(){
        try {
            ArrayList<Player> playerList = PlayerDataStore.getAllPlayers();

            // Sort list of players based on MMR comparison (anonymous function assignment)
            playerList.sort((player1, player2) -> {
                int MMR1 = player1.getGlobalMMR();
                int MMR2 = player2.getGlobalMMR();
                return Integer.compare(MMR2, MMR1);
            });
            return(FXCollections.observableArrayList(playerList));
        } catch (IOException e){
            return null;
        }
    }
}