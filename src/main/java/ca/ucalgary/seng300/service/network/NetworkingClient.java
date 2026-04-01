package ca.ucalgary.seng300.service.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.UUID;

public class NetworkingClient {
    private static final int SHORT_ID_LENGTH = 8;

    public interface NetworkEventListener {
        void onGameStart(String roomId, String gameType);
        void onMoveReceived(String moveData);
    }

    private NetworkEventListener eventListener;

    public void setNetworkEventListener(NetworkEventListener listener) {
        this.eventListener = listener;
    }
        /**
         * Sends a message (as a String) to the server. Used for sending JSON or plain text.
         */
        public void sendMessage(String message) {
            if (out != null && connected) {
                out.println(message);
            }
        }
    private final String serverAddress;
    private final int serverPort;
    private final String clientId;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean connected = false;
    private String currentRoomId;

    public NetworkingClient(String serverAddress, int serverPort) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
        this.clientId = UUID.randomUUID().toString();
    }

    public synchronized boolean connect() {
        try {
            socket = new Socket(serverAddress, serverPort);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            connected = true;
            System.out.println("[NetworkingClient] Connected to server at " + serverAddress + ":" + serverPort);
            Thread.startVirtualThread(this::readMessages);
            return true;
        } catch (IOException e) {
            System.err.println("[NetworkingClient] Connection failed: " + e.getMessage());
            connected = false;
            return false;
        }
    }

    public synchronized void disconnect() {
        connected = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("[NetworkingClient] Disconnected");
        } catch (IOException e) {
            System.err.println("[NetworkingClient] Error disconnecting: " + e.getMessage());
        }
    }

    public void registerToRoom(String roomId, String opponentId, String opponentLabel, String gameType) {
        this.currentRoomId = roomId;
        String joinMsg = String.format("{\"type\":\"join\",\"roomId\":\"%s\",\"opponentId\":\"%s\",\"opponentLabel\":\"%s\",\"gameType\":\"%s\"}",
            roomId, opponentId, opponentLabel, gameType);
        if (out != null) {
            out.println(joinMsg);
        }
    }

    public synchronized void submitMove(String playerId, String moveData, long timeoutMs) {
        String moveMsg = String.format("{\"type\":\"move\",\"data\":\"%s\"}", moveData);
        if (out != null) {
            out.println(moveMsg);
        }
    }

    private void readMessages() {
        try {
            String line;
            while (connected && (line = in.readLine()) != null) {
                if (line.startsWith("{")) {
                    try {
                        org.json.JSONObject msg = new org.json.JSONObject(line);
                        String type = msg.optString("type", "");
                        if ("start".equals(type)) {
                            String roomId = msg.optString("roomId");
                            String gameType = msg.optString("gameType");
                            System.out.println("[NetworkingClient] Game ready room=" + shortId(roomId) + " game=" + gameType);
                            if (eventListener != null) {
                                eventListener.onGameStart(roomId, gameType);
                            }
                        } else if ("move".equals(type)) {
                            String moveData = msg.optString("data", "");
                            if (eventListener != null) {
                                eventListener.onMoveReceived(moveData);
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("[NetworkingClient] Error parsing message: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            if (connected) {
                System.err.println("[NetworkingClient] Connection lost: " + e.getMessage());
            }
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public String getClientId() {
        return clientId;
    }

    public String getCurrentRoomId() {
        return currentRoomId;
    }

    private String shortId(String id) {
        if (id == null) {
            return "unknown";
        }

        if (id.length() <= SHORT_ID_LENGTH) {
            return id;
        }

        return id.substring(0, SHORT_ID_LENGTH);
    }
}