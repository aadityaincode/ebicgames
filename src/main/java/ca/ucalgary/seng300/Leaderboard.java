package ca.ucalgary.seng300;

import java.io.IOException;
import java.util.ArrayList;

import static ca.ucalgary.seng300.PlayerDataStore.getAllPlayers;

/***
 * Leaderboard class for handling Player wins and getting top scoring players
 * @author vipulasundar
 * @version 1.0
 */
public class Leaderboard {

    /***
     * method for updating player standings
     * @param playerID
     * i actually can't tell why this method is needed in leaderboard class
     */
    public void updatePlayer(int playerID){

    }

    /***
     * method for finding top ranking players
     * @return top ten highest ranked players by MMR
     * @throws IOException for reading from PlayerDatabase.json file
     */
    public ArrayList<String> getTopPlayersByRank() throws IOException {
        return null;
    }
}
