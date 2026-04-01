package ca.ucalgary.seng300.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import ca.ucalgary.seng300.domain.GameStats;
import ca.ucalgary.seng300.domain.Player;

/**
 * Player database stub for handling platform data
 * @author Caleb Gacek (caleb.gacek@ucalgary.ca)
 * @version 1.0
 */

public class PlayerDataStore {
    public static String filePath = "src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json";
    /**
     * Primary method for adding a player to the database
     * @param player the player instance that will be added to the database
     * @return true if the player was successfully added, false if there was an error or the player already exists in the database
     */
    public static void addPlayer(Player player) throws IOException {
        Map<String, GameStats> playerStats = player.getAllStats();
        String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath)));
        JSONObject root = new JSONObject(content);
        JSONArray playersArray = root.optJSONArray("players");
        if (playersArray == null) {
            playersArray = new JSONArray();
            root.put("players", playersArray);
        }
        JSONObject newPlayer = new JSONObject();
        newPlayer.put("username", player.getUsername());
        newPlayer.put("playerId", player.getPlayerId());
        newPlayer.put("status", player.getStatus());
        newPlayer.put("globalMMR", player.getGlobalMMR());
        JSONObject statsByGame = new JSONObject();
        for  (Map.Entry<String, GameStats> entry : playerStats.entrySet()) {
            GameStats s = entry.getValue();
            JSONObject gameNode = new JSONObject();
            gameNode.put("gameType", s.getGameType());
            gameNode.put("gamesPlayed", s.getGamesPlayed());
            gameNode.put("wins", s.getWins());
            gameNode.put("losses", s.getLosses());
            gameNode.put("ties", s.getTies());
            statsByGame.put(entry.getKey(), gameNode);
        }
        newPlayer.put("statsByGame", statsByGame);
        playersArray.put(newPlayer);
        java.nio.file.Files.write(java.nio.file.Paths.get(filePath), root.toString(2).getBytes());
    }

    /**
     * Primary method for removing a player from the database
     * @param playerId the ID of the player to be removed from the database
     * @return true if the player was successfully removed, false if there was an error or the player does not exist in the database
     */
    public static void removePlayer(String playerId) throws IOException {
        String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath)));
        org.json.JSONObject root = new org.json.JSONObject(content);
        org.json.JSONArray playersArray = root.optJSONArray("players");
        if (playersArray == null) return;
        for (int i = 0; i < playersArray.length(); i++) {
            org.json.JSONObject playerObj = playersArray.getJSONObject(i);
            if (playerId.equals(String.valueOf(playerObj.opt("playerId")))) {
                playersArray.remove(i);
                break;
            }
        }
        java.nio.file.Files.write(java.nio.file.Paths.get(filePath), root.toString(2).getBytes());
    }

    public static Boolean updatePlayer(Player player) throws IOException {
        String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath)));
        JSONObject root = new JSONObject(content);
        JSONArray playersArray = root.optJSONArray("players");
        if (playersArray == null) {
            return false;
        }
        for (int i = 0; i < playersArray.length(); i++) {
            JSONObject playerObj = playersArray.getJSONObject(i);
            if (player.getPlayerId().equals(String.valueOf(playerObj.opt("playerId")))) {
                JSONObject updatedPlayer = new JSONObject();
                updatedPlayer.put("username", player.getUsername());
                updatedPlayer.put("playerId", player.getPlayerId());
                updatedPlayer.put("status", player.getStatus());
                updatedPlayer.put("globalMMR", player.getGlobalMMR());
                JSONObject statsByGame = new JSONObject();
                for (Map.Entry<String, GameStats> entry : player.getAllStats().entrySet()) {
                    GameStats s = entry.getValue();
                    JSONObject gameNode = new JSONObject();
                    gameNode.put("gameType", s.getGameType());
                    gameNode.put("gamesPlayed", s.getGamesPlayed());
                    gameNode.put("wins", s.getWins());
                    gameNode.put("losses", s.getLosses());
                    gameNode.put("ties", s.getTies());
                    statsByGame.put(entry.getKey(), gameNode);
                }
                updatedPlayer.put("statsByGame", statsByGame);
                playersArray.put(i, updatedPlayer);
                java.nio.file.Files.write(java.nio.file.Paths.get(filePath), root.toString(2).getBytes());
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
    public static Player findPlayerByPlayerId(String playerId) throws IOException {
        ArrayList<Player> players = getAllPlayers();
        for (Player player : players){
            if(player.getPlayerId().equals(playerId)){
                return player;
            }
        }
        return null;
    }

    /**
     * Retrieve a player by username (case-insensitive).
     *
     * @param username the username to search for
     * @return the player if found, otherwise null
     */
    public static Player findPlayerByUsername(String username) throws IOException {
        if (username == null || username.isBlank()) {
            return null;
        }
        ArrayList<Player> players = getAllPlayers();
        for (Player player : players) {
            if (player.getUsername() != null && player.getUsername().equalsIgnoreCase(username)) {
                return player;
            }
        }
        return null;
    }

    /**
     * Check if a player exists given a specified player ID
     * @param playerId the ID of the player object
     * @return true if the player exists, otherwise false
     */
    public static boolean playerExists(String playerId) throws IOException {
        ArrayList<Player> players = getAllPlayers();
        for (Player player : players) {
            if(player.getPlayerId().equals(playerId)){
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
        String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath)));
        JSONObject root = new JSONObject(content);
        JSONArray playersNode = root.optJSONArray("players");
        ArrayList<Player> players = new ArrayList<>();
        if (playersNode == null) return players;
        for (int i = 0; i < playersNode.length(); i++) {
            JSONObject node = playersNode.getJSONObject(i);
            Player player = new Player(String.valueOf(node.opt("playerId")));
            player.updateUsername(node.optString("username", ""));
            player.setGlobalMMR(node.optInt("globalMMR", 0));
            JSONObject statsNode = node.optJSONObject("statsByGame");
            if (statsNode != null){
                for (String key : statsNode.keySet()) {
                    JSONObject s = statsNode.getJSONObject(key);
                    GameStats stats = new GameStats(s.optString("gameType", ""));
                    stats.setGameStats(
                            s.optString("gameType", ""),
                            s.optInt("gamesPlayed", 0),
                            s.optInt("wins", 0),
                            s.optInt("losses", 0),
                            s.optInt("ties", 0)
                    );
                    player.setGameStats(key, stats);
                }
            }
            players.add(player);
        }
        return players;
    }

    /**
     * Return a list of all players in the database who are currently online
     * @return a list of all active player objects
     */
    //test
    public static ArrayList<Player> getActivePlayers() throws IOException {
        ArrayList<Player> activePlayers = new ArrayList<>();
        ArrayList<Player> allPlayers = getAllPlayers();
        for (Player player : allPlayers) {
            if (Boolean.TRUE.equals(player.getStatus())) {
                activePlayers.add(player);
            }
        }
        return activePlayers;
    }
}