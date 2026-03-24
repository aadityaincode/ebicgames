package ca.ucalgary.seng300.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

/**
 * Party class that keeps tracks of players in a party.
 * @author Denis Torjai
 * @version 1.0
 */

public class Party {

    // Variables
    String RandomCharacters = "1234567890abcdefghijklnmopqrstuvwxyz";

    // Implement hashmap of players, and playerID in party.
    HashMap<String, ArrayList<Integer>> Parties = new HashMap<>();

    // Creates a party, stores information in hashmap and returns string

    /** Creates a party
     * @param PlayerID The creator of the original party
     */

    public String CreateParty(Integer PlayerID) {

        Random random = new Random();

        // Generate Random String
        StringBuilder PartyID = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            // Get a random character, and append into PartyID
            int character = random.nextInt(RandomCharacters.length());
            PartyID.append(RandomCharacters.charAt(character));
        }

        // Add Player to an Array & Append to Hashmap
        ArrayList<Integer> players = new ArrayList<>();
        players.add(PlayerID);

        // Append to Hashmap
        Parties.put(PartyID.toString(), players);

        return PartyID.toString();
    }

    // Join Party, Maps PartyID to hashmap entry

    /** Joining a party
     * @param PartyID the party to join
     * @param PlayerID the player that joins the party
     */

    public void JoinParty(String PartyID, Integer PlayerID) {
        if (Parties.containsKey(PartyID)) {
            Parties.get(PartyID).add(PlayerID);
        }
    }

    // Leaves a party, deletes it if party is empty

    /** Joining a party
     * @param PartyID the party to leave
     * @param PlayerID the player that leaves the party
     */

    public void LeaveParty(String PartyID, Integer PlayerID) {
        // Checks if Party exists
        if (Parties.containsKey(PartyID)) {
            // Checks if player is in party
            if (Parties.get(PlayerID).contains(PlayerID)) {
                // removes player and deletes party
                Parties.get(PartyID).remove(PlayerID);
                if (Parties.get(PartyID).isEmpty()) {
                    Parties.remove(PartyID);
                }
            }
        }
    }

}
