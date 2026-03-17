package ca.ucalgary.seng300;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;

/**
 * Player database stub for handling platform data
 * @author Caleb Gacek (caleb.gacek@ucalgary.ca)
 * @version 1.0
 */

public class PlayerDataStore {
    /**
     * Primary method for adding a player to the database
     * @param player the player instance that will be added to the database
     * @return true if the player was successfully added, false if there was an error or the player already exists in the database
     */
    public boolean addPlayer(Player player) {
        return false;
    }

    /**
     * Primary method for removing a player from the database
     * @param playerId the ID of the player to be removed from the database
     * @return true if the player was successfully removed, false if there was an error or the player does not exist in the database
     */
    public boolean removePlayer(int playerId) {


        return false;
    }

    /**
     * Retrieve a player instance using a specified player ID
     * @param playerId the ID of the player object
     * @return the player object represented by the player ID, or null if a player does not exist
     */
    public Player findPlayerByPlayerId(int playerId) {
        return null;
    }

    /**
     * Check if a player exists given a specified player ID
     * @param playerId the ID of the player object
     * @return true if the player exists, otherwise false
     */
    public boolean playerExists(int playerId) {
        return false;
    }

    /**
     * Return a list of all players in the database
     * @return a list of all player objects
     */
    public ArrayList<Player> getAllPlayers(String filePath) {

        return new ArrayList<Player>();}

    /**
     * Return a list of all players in the database who are currently online
     * @return a list of all active player objects
     */
    public ArrayList<Player> getActivePlayers() {
        return new ArrayList<Player>();
    }
}