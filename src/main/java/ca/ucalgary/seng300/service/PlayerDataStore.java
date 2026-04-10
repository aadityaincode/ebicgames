package ca.ucalgary.seng300.service;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.PlatformCore;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ca.ucalgary.seng300.domain.GameStats;
import ca.ucalgary.seng300.domain.Player;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

/**
 * Player database stub for handling platform data
 * Utilizes JSON file database for storing player and game data
 * @version 1.3
 */

public class PlayerDataStore {
    private static final PlatformCore platformCore = ServerApp.getPlatformCore();

    /**
     * Primary method for adding a player to the database
     * @param player the player instance that will be added to the database
     */
    public static void addPlayer(Player player) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, GameStats> playerStats = player.getAllStats();
        JsonNode root = mapper.readTree(new File(platformCore.getPlayerDatabasePath()));
        ArrayNode playersArray = (ArrayNode) root.get("players");

        // Create new JSON node for the database
        ObjectNode newPlayer = mapper.createObjectNode();
        ObjectNode statsByGame = mapper.createObjectNode();
        newPlayer.put("playerId", player.getPlayerId());
        newPlayer.put("username", player.getUsername());
        newPlayer.put("globalMMR", player.getGlobalMMR());
        newPlayer.put("status", player.getStatus());

        // Fill in statsByGame node
        for (Map.Entry<String, GameStats> entry : playerStats.entrySet()) {
            ObjectNode gameNode = mapper.createObjectNode();
            GameStats s = entry.getValue();
            gameNode.put("gameType", s.getGameType());
            gameNode.put("gamesPlayed", s.getGamesPlayed());
            gameNode.put("wins", s.getWins());
            gameNode.put("losses", s.getLosses());
            gameNode.put("ties", s.getTies());
            statsByGame.put(entry.getKey(), gameNode);
        }
        newPlayer.set("statsByGame", statsByGame);
        playersArray.add(newPlayer);
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(platformCore.getPlayerDatabasePath()), root);
    }

    /**
     * Primary method for removing a player from the database
     * @param playerId the ID of the player to be removed from the database
     */
    public static void removePlayer(int playerId) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(platformCore.getPlayerDatabasePath()));
        ArrayNode playersArray = (ArrayNode) root.get("players");

        // Loop through database until finding the target player
        for (int i = 0; i < playersArray.size(); i++) {
            if (playersArray.get(i).get("playerId").asInt() == playerId) {
                playersArray.remove(i);
                break;
            }
        }
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(platformCore.getPlayerDatabasePath()), root);
    }

    /**
     * Primary method for updating a player in the database
     * @param player the player to be updated
     * @return true if player is found and updated, otherwise false
     */
    public static Boolean updatePlayer(Player player) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(platformCore.getPlayerDatabasePath()));
        ArrayNode playersArray = (ArrayNode) root.get("players");

        // Loop through database until finding the target player
        for (int i = 0; i < playersArray.size(); i++) {
            if (playersArray.get(i).get("playerId").asInt() == player.getPlayerId()) {
                ObjectNode updatedPlayer = mapper.createObjectNode();
                ObjectNode statsByGame = mapper.createObjectNode();
                updatedPlayer.put("playerId", player.getPlayerId());
                updatedPlayer.put("username", player.getUsername());
                updatedPlayer.put("globalMMR", player.getGlobalMMR());
                updatedPlayer.put("status", player.getStatus());

                // Fill in statsByGame node
                for (Map.Entry<String, GameStats> entry : player.getAllStats().entrySet()) {
                    ObjectNode gameNode = mapper.createObjectNode();
                    GameStats s = entry.getValue();
                    gameNode.put("gameType", s.getGameType());
                    gameNode.put("gamesPlayed", s.getGamesPlayed());
                    gameNode.put("wins", s.getWins());
                    gameNode.put("losses", s.getLosses());
                    gameNode.put("ties", s.getTies());
                    statsByGame.put(entry.getKey(), gameNode);
                }
                updatedPlayer.set("statsByGame", statsByGame);
                playersArray.set(i, updatedPlayer);
                mapper.writerWithDefaultPrettyPrinter().writeValue(new File(platformCore.getPlayerDatabasePath()), root);
                return true;
            }
        }
        return false;
    }

    /**
     * Retrieve a player instance using a specified player ID
     * @param playerId the ID of the player object
     * @return the player object represented by the player ID, or null if a player does not exist
     */
    public static Player findPlayerByPlayerId(int playerId) throws IOException {
        for (Player player : getAllPlayers()){
            if (player.getPlayerId() == playerId) {
                return player;
            }
        }
        return null;
    }

    /**
     * Retrieve a player by string username
     * @param username the username to search for
     * @return the player if found, otherwise null
     */
    public static Player findPlayerByUsername(String username) throws IOException {
        if (username != null && !username.isBlank()) {
            for (Player player : getAllPlayers()) {
                if (player.getUsername() != null && player.getUsername().equalsIgnoreCase(username)) {
                    return player;
                }
            }
        }
        return null;
    }

    /**
     * Check if a player exists given a specified player ID
     * @param playerId the ID of the player object
     * @return true if the player exists, otherwise false
     */
    public static boolean playerExists(int playerId) throws IOException {
        for (Player player : getAllPlayers()) {
            if(player.getPlayerId() == playerId){
                return true;
            }
        }
        return false;
    }

    /**
     * Return a list of all players in the database
     * @return a list of all player objects
     */
    public static ArrayList<Player> getAllPlayers() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(platformCore.getPlayerDatabasePath()));
        JsonNode playersNode = root.get("players");
        ArrayList<Player> players = new ArrayList<>();

        // Loop through player nodes
        for (JsonNode node : playersNode) {
            Player player = new Player(node.get("playerId").asInt());
            player.updateUsername(node.get("username").asText());
            player.setGlobalMMR(node.get("globalMMR").asInt());
            player.setGlobalRank(player.getGlobalRank());
            JsonNode statsNode = node.get("statsByGame");

            // Ensure player stats node exists
            if (statsNode != null){
                statsNode.fields().forEachRemaining(entry -> {
                    JsonNode s = entry.getValue();
                    GameStats stats = new GameStats(s.get("gameType").asText());
                    stats.setGameStats(s.get("gameType").asText(), s.get("gamesPlayed").asInt(), s.get("wins").asInt(), s.get("losses").asInt(), s.get("ties").asInt());
                    player.setGameStats(entry.getKey(), stats);
                });
            }
            players.add(player);
        }
        return players;
    }

    /**
     * Return a list of all players in the database who are currently online
     * @return a list of all active player objects
     */
    public static ArrayList<Player> getActivePlayers() throws IOException {
        ArrayList<Player> activePlayers = new ArrayList<>();
        for (Player player : getAllPlayers()) {
            if(player.getStatus() == Boolean.TRUE){
                activePlayers.add(player);
            }
        }
        return activePlayers;
    }
}