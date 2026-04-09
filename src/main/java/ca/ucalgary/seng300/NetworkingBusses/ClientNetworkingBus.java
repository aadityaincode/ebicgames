package ca.ucalgary.seng300.NetworkingBusses;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import ca.ucalgary.seng300.service.RegistrationStatus;

public class ClientNetworkingBus {

    HttpClient Client;

    public ClientNetworkingBus() {
        this.Client = HttpClient.newHttpClient();
    }

    // Register Method, submits Username and Password to the server
    public RegistrationStatus Register(String Username, String Password) throws IOException, InterruptedException {
        String body = "username=" + Username + "&password=" + Password;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/register"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
        try {
            return RegistrationStatus.valueOf(response.body().trim());
        } catch (IllegalArgumentException e) {
            return RegistrationStatus.PERSISTENCE_ERROR;
        }
    }

    // Returns matchmaking Queue Size
    public String GetMatchmakingQueueSize(String gameType) {
        String body = "gameType=" + gameType;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getmatchmakingqueuesize"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Returns Matchmaking Last Match Type
    public String getMatchmakingLastMatchType(String gameType) {
        String body = "gameType=" + gameType;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getmatchmakinglastmatchtype"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Submits Login to the Server, returns if login is successful.
    public Boolean authenticate(String username, String password) throws IOException, InterruptedException {
        String body = "username=" + username + "&password=" + password;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/authenticate"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
        return Boolean.parseBoolean(response.body().trim());
    }

    // Join Queue Method
    public void JoinQueue(Integer PlayerID, String GameType) {
        String body = "playerid=" + PlayerID + "&gametype=" + GameType;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/joinqueue"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Join Queue Method
    public void LeaveQueue(Integer PlayerID, String GameType) {
        String body = "playerid=" + PlayerID + "&gametype=" + GameType;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/leavequeue"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Returns Session ID
    public String GetSessionID(Integer PlayerID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getsessionid?playerid=" + PlayerID))
                .GET()
                .build();

        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Submits a Move to the server
    public void SubmitMove(String SessionID, int PlayerID, String Move) {
        String body = "playerid=" + PlayerID + "&sessionid=" + SessionID + "&move=" + Move;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/submitmove"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Gets Current State of the game
    public String GetState(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getstate?sessionid=" + SessionID))
                .GET()
                .build();

        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Get Current Turn, Returns PlayerID
    public String GetCurrentTurn(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getcurrentturn?sessionid=" + SessionID))
                .GET()
                .build();
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Gets the ID of the winner of the game based off of SessionID.
    public String GetWinnerID(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getwinnerid?sessionid=" + SessionID))
                .GET()
                .build();
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Gets the game type for a session so the correct game can be reopened
    public String GetGameType(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getgametype?sessionid=" + SessionID))
                .GET()
                .build();
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "";
        }
    }

    // Gets the current quit status for a player in a session
    public String GetQuitStatus(String SessionID, int PlayerID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getquitstatus?sessionid=" + SessionID + "&playerid=" + PlayerID))
                .GET()
                .build();
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "NONE";
        }
    }

    // marks the session as pending quit without ending it immediately
    public boolean RequestQuit(String SessionID, int PlayerID) {
        String body = "playerid=" + PlayerID + "&sessionid=" + SessionID;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/requestquit"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return "OK".equalsIgnoreCase(response.body().trim());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Resumes a session that is currently pending quit
    public boolean ResumeQuit(String SessionID, int PlayerID) {
        String body = "playerid=" + PlayerID + "&sessionid=" + SessionID;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/resumequit"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return "OK".equalsIgnoreCase(response.body().trim());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    // dismisses a pending quit session and treats it as a forfeit
    public boolean DismissQuit(String SessionID, int PlayerID) {
        String body = "playerid=" + PlayerID + "&sessionid=" + SessionID;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/dismissquit"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return "OK".equalsIgnoreCase(response.body().trim());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Gets the list of players in a session
    public String GetPlayers(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getplayers?sessionid=" + SessionID))
                .GET()
                .build();
        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "0";
        }
    }

    // Ends a game session on the server
    public void EndGameSession(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/endsession?sessionid=" + SessionID))
                .DELETE()
                .build();
        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Game session " + SessionID + " ended on server");
            System.out.flush();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Send a chat message to the session
    public void SendChatMessage(String SessionID, int PlayerID, String Message) {
        String body = "sessionid=" + SessionID + "&playerid=" + PlayerID + "&message=" + 
                java.net.URLEncoder.encode(Message, java.nio.charset.StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/sendchat"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Get all chat messages from a session
    public String GetChatMessages(String SessionID) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getchat?sessionid=" + SessionID))
                .GET()
                .build();

        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "";
        }
    }

    // Send a global lobby chat message
    public void SendGlobalLobbyChatMessage(int PlayerID, String Message) {
        String body = "playerid=" + PlayerID + "&message=" + 
                java.net.URLEncoder.encode(Message, java.nio.charset.StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/sendlobbychat"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            Client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Get all global lobby chat messages
    public String GetGlobalLobbyChatMessages() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/getlobbychat"))
                .GET()
                .build();

        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "";
        }
    }

    // Update account settings (username/password)
    public String updateAccount(int PlayerID, String field, String value) {
        String body = "playerid=" + PlayerID + "&field=" + field + "&value=" + 
                java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:3000/updateaccount"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            HttpResponse<String> response = Client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "Error";
        }
    }

}
