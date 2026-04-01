package ca.ucalgary.seng300.service.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.json.JSONException;
import org.json.JSONObject;

import ca.ucalgary.seng300.app.MainApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.domain.Player;

public class NetworkingServer {
    private static final int SHORT_ID_LENGTH = 8;
    private final int port;
    private ServerSocket serverSocket;
    private boolean running = false;
    private final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<ClientHandler>> roomClients = new ConcurrentHashMap<>();
    private final Set<String> startedRooms = ConcurrentHashMap.newKeySet();

    public NetworkingServer(int port) {
        this.port = port;
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("[NetworkingServer] Started on port " + port);

            new Thread(() -> {
                while (running) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        ClientHandler handler = new ClientHandler(clientSocket);
                        clients.add(handler);
                        new Thread(handler).start();
                        System.out.println("[NetworkingServer] Client connected id=" + shortId(handler.getClientId()));
                    } catch (IOException e) {
                        if (running) {
                            System.err.println("[NetworkingServer] Error accepting connection: " + e.getMessage());
                        }
                    }
                }
            }).start();
        } catch (IOException e) {
            System.err.println("[NetworkingServer] Failed to start server: " + e.getMessage());
            running = false;
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            for (ClientHandler handler : clients) {
                handler.closeConnection();
            }
            System.out.println("[NetworkingServer] Stopped");
        } catch (IOException e) {
            System.err.println("[NetworkingServer] Error stopping server: " + e.getMessage());
        }
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final String clientId;
        private PrintWriter out;
        private BufferedReader in;
        private boolean connected = true;
        private String roomId;
        private String gameType;
        private String playerLabel;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            this.clientId = UUID.randomUUID().toString();
        }

        public String getClientId() {
            return clientId;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String line;
                while (connected && (line = in.readLine()) != null) {
                    processIncomingLine(line);
                }
            } catch (IOException e) {
                System.err.println("[NetworkingServer] Client error: " + e.getMessage());
            } finally {
                closeConnection();
            }
        }

        private void processIncomingLine(String line) {
            if (!line.startsWith("{")) {
                out.println("echo: " + line);
                return;
            }

            try {
                JSONObject message = new JSONObject(line);
                handleJsonMessage(message, line);
            } catch (JSONException e) {
                out.println("{\"type\":\"error\",\"msg\":\"unknown type\"}");
            }
        }

        private void handleJsonMessage(JSONObject message, String rawLine) {
            String type = message.optString("type", "");
            switch (type) {
                case "move" -> broadcast(rawLine);
                case "join" -> handleJoinMessage(message);
                default -> out.println("{\"type\":\"error\",\"msg\":\"unknown type\"}");
            }
        }

        private void handleJoinMessage(JSONObject joinMsg) {
            try {
                this.roomId = joinMsg.optString("roomId", "room-" + clientId);
                this.gameType = joinMsg.optString("gameType", "TicTacToe");
                this.playerLabel = joinMsg.optString("opponentLabel", "RemotePlayer");

                System.out.println(
                    "[NetworkingServer] Join id=" + shortId(clientId)
                        + " room=" + shortId(this.roomId)
                        + " game=" + this.gameType
                );

                CopyOnWriteArrayList<ClientHandler> room =
                    roomClients.computeIfAbsent(this.roomId, ignored -> new CopyOnWriteArrayList<>());
                if (!room.contains(this)) {
                    room.add(this);
                }

                out.println("{\"type\":\"ack\",\"msg\":\"joined\"}");

                if (room.size() == 1) {
                    // First client is remote player in host flow. Ask host app to self-connect.
                    PlatformCore core = MainApp.getPlatformCore();
                    core.notifyRemoteJoin(this.roomId, this.gameType);
                }

                if (room.size() >= 2 && startedRooms.add(this.roomId)) {
                    startRoomSessionAndBroadcast(this.roomId, this.gameType, room);
                }
            } catch (RuntimeException e) {
                out.println("{\"type\":\"error\",\"msg\":\"join parse error\"}");
            }
        }

        public void closeConnection() {
            connected = false;
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                // ignore
            }
            if (roomId != null) {
                CopyOnWriteArrayList<ClientHandler> room = roomClients.get(roomId);
                if (room != null) {
                    room.remove(this);
                    if (room.isEmpty()) {
                        roomClients.remove(roomId);
                        startedRooms.remove(roomId);
                    }
                }
            }
            clients.remove(this);
        }
    }

    private void startRoomSessionAndBroadcast(String roomId, String gameType, CopyOnWriteArrayList<ClientHandler> room) {
        if (room.size() < 2) {
            return;
        }

        ClientHandler first = room.get(0);
        ClientHandler second = room.get(1);

        Player player1 = new Player(first.clientId);
        player1.updateUsername(first.playerLabel != null ? first.playerLabel : "Player1");

        Player player2 = new Player(second.clientId);
        player2.updateUsername(second.playerLabel != null ? second.playerLabel : "Player2");

        PlatformCore core = MainApp.getPlatformCore();
        core.startSession(roomId, gameType, player1, player2);

        System.out.println("[NetworkingServer] Game start room=" + shortId(roomId) + " game=" + gameType);

        String startMsg = "{\"type\":\"start\",\"msg\":\"game ready\",\"roomId\":\"" + roomId + "\",\"gameType\":\"" + gameType + "\"}";
        for (ClientHandler handler : room) {
            if (handler.out != null) {
                handler.out.println(startMsg);
            }
        }
    }

    private void broadcast(String msg) {
        for (ClientHandler handler : clients) {
            if (handler.out != null) {
                handler.out.println(msg);
            }
        }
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

