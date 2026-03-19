package ca.ucalgary.seng300;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import static ca.ucalgary.seng300.PlayerDataStore.getAllPlayers;

/***
 * Leaderboard class for handling Player wins and getting top scoring players
 * @author vipulasundar
 * @version 1.0
 */
public class Leaderboard{

    /***
     * method for updating player standings
     * @param playerID
     * i actually can't tell why this method is needed in leaderboard class
     */
    public void updatePlayer(int playerID){
//update player standings in leaderboard
        //without writing to database?
    }

    /***
     * method for finding top ranking players
     * @return top ten highest ranked players by MMR
     * @throws IOException for reading from PlayerDatabase.json file
     */

    public static ObservableList<Player> getTopPlayersByRank(){
        try {
            ArrayList<Player> playerList = PlayerDataStore.getAllPlayers("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
            playerList.sort((player1, player2) -> {
                //Player a = (Player) player1;
                int MMR1 = player1.getGlobalMMR();
                int MMR2 = player2.getGlobalMMR();
                return Integer.compare(MMR2, MMR1);
            });
            return(FXCollections.observableArrayList(playerList));

        } catch (IOException e){
            return null;
        }

    }

    public static ArrayList<Player> getTopPlayersByRank(String filePath){
        try {
            ArrayList<Player> playerList = PlayerDataStore.getAllPlayers(filePath);
            playerList.sort((player1, player2) -> {
                //Player a = (Player) player1;
                int MMR1 = player1.getGlobalMMR();
                int MMR2 = player2.getGlobalMMR();
                return Integer.compare(MMR2, MMR1);
            });
            return(playerList);

        } catch (IOException e){
            return null;
        }

    }

}
