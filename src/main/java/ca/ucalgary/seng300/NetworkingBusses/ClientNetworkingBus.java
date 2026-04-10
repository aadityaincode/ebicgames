package ca.ucalgary.seng300.NetworkingBusses;

import ca.ucalgary.seng300.service.RegistrationStatus;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Main networking client class that enables client-to-server communication
 * Accessed from all controllers for accessing platform core methods
 * @version 1.1
 */

public class ClientNetworkingBus {
    private final HttpClient Client = HttpClient.newHttpClient();

    // Networking method for player registration
    public RegistrationStatus Register(String Username, String Password) throws IOException, InterruptedException {
        String body = "username=" + Username + "&password=" + Password;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/register")).header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());

        // Attempt server communication
        try {
            return RegistrationStatus.valueOf(response.body().trim());
        } catch (IllegalArgumentException e) {
            return RegistrationStatus.PERSISTENCE_ERROR;
        }
    }

    // Networking method for logging in
    public Boolean authenticate(String username, String password) throws IOException, InterruptedException {
        String body = "username=" + username + "&password=" + password;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/authenticate")).header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
        return Boolean.parseBoolean(response.body().trim());
    }

    // Networking method for updating account
    public String updateAccount(int PlayerID, String field, String value) {
        String body = "playerid=" + PlayerID + "&field=" + field + "&value=" + java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/updateaccount")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "Error";
        }
    }



    // Networking method for joining a queue
    public void JoinQueue(Integer PlayerID, String GameType) {
        String body = "playerid=" + PlayerID + "&gametype=" + GameType;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/joinqueue")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Networking method for leaving a queue
    public void LeaveQueue(Integer PlayerID, String GameType) {
        String body = "playerid=" + PlayerID + "&gametype=" + GameType;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/leavequeue")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Networking method for matchmaking queue size
    public String GetMatchmakingQueueSize(String gameType) {
        String body = "gameType=" + gameType;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getmatchmakingqueuesize")).header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Networking method for matchmaking match type
    public String getMatchmakingLastMatchType(String gameType) {
        String body = "gameType=" + gameType;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getmatchmakinglastmatchtype")).header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }



    // Networking method for getting session ID
    public String GetSessionID(Integer PlayerID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getsessionid?playerid=" + PlayerID)).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Networking method for game states
    public String GetState(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getstate?sessionid=" + SessionID)).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Networking method for current turn
    public String GetCurrentTurn(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getcurrentturn?sessionid=" + SessionID)).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Networking method for getting winner ID
    public String GetWinnerID(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getwinnerid?sessionid=" + SessionID)).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Networking method for game type
    public String GetGameType(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getgametype?sessionid=" + SessionID)).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "";
        }
    }

    // Networking method for getting players
    public String GetPlayers(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getplayers?sessionid=" + SessionID)).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }



    // Networking method for submitting moves
    public void SubmitMove(String SessionID, int PlayerID, String Move) {
        String body = "playerid=" + PlayerID + "&sessionid=" + SessionID + "&move=" + Move;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/submitmove")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Networking method for ending game session
    public void EndGameSession(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/endsession?sessionid=" + SessionID)).DELETE().build();

        // Attempt server communication
        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Game session " + SessionID + " ended on server");
            System.out.flush();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }



    // Networking method for sending chat messages
    public void SendChatMessage(String SessionID, int PlayerID, String Message) {
        String body = "sessionid=" + SessionID + "&playerid=" + PlayerID + "&message=" + java.net.URLEncoder.encode(Message, java.nio.charset.StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/sendchat")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Networking method for getting chat messages
    public String GetChatMessages(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getchat?sessionid=" + SessionID)).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "";
        }
    }

    // Networking method for lobby chat messages
    public void SendGlobalLobbyChatMessage(int PlayerID, String Message) {
        String body = "playerid=" + PlayerID + "&message=" + java.net.URLEncoder.encode(Message, java.nio.charset.StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/sendlobbychat")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Networking method for lobby chat messages
    public String GetGlobalLobbyChatMessages() {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getlobbychat")).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "";
        }
    }



    // Networking method for quit status
    public String GetQuitStatus(String SessionID, int PlayerID) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/getquitstatus?sessionid=" + SessionID + "&playerid=" + PlayerID)).GET().build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "NONE";
        }
    }

    // Networking method for requesting quit
    public boolean RequestQuit(String SessionID, int PlayerID) {
        String body = "playerid=" + PlayerID + "&sessionid=" + SessionID;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/requestquit")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return "OK".equalsIgnoreCase(response.body().trim());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Networking method for resuming after quitting
    public boolean ResumeQuit(String SessionID, int PlayerID) {
        String body = "playerid=" + PlayerID + "&sessionid=" + SessionID;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/resumequit")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return "OK".equalsIgnoreCase(response.body().trim());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Networking method for dismissing quit state
    public boolean DismissQuit(String SessionID, int PlayerID) {
        String body = "playerid=" + PlayerID + "&sessionid=" + SessionID;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:3000/dismissquit")).header("Content-Type", "application/x-www-form-urlencoded").PUT(HttpRequest.BodyPublishers.ofString(body)).build();

        // Attempt server communication
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return "OK".equalsIgnoreCase(response.body().trim());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }
}