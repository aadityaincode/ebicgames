package ca.ucalgary.seng300.app;

import java.util.Objects;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.service.RegistrationStatus;
import io.javalin.Javalin;

public class ServerApp {

    // Create Platform Core
    private static final PlatformCore PLATFORM_CORE = new PlatformCore();

    public static PlatformCore getPlatformCore() {
        return PLATFORM_CORE;
    }

    // Main Server Entrypoint
    public static void main(String[] args) {
        PLATFORM_CORE.initialize();

        // Create Server Instance
        Javalin app = Javalin.create().start(3000);

        // Server Running
        app.get("/", ctx -> ctx.result("Server is running"));

        // API Calls

        // Registration Endpoint
        app.post("/register", ctx -> {
            // Get Data Request
            String username = ctx.formParam("username");
            String password = ctx.formParam("password");

            // Attempt to register
            RegistrationStatus status = PLATFORM_CORE.register(username,password);

            // Send Success/Fail back to client
            if (status == RegistrationStatus.SUCCESS) {
                ctx.status(201).result("SUCCESS"); // ← was "Account created successfully."
            } else {
                ctx.status(400).result(status.name());
            }
        });

        // Get Queue Size Endpoint
        app.post("/getmatchmakingqueuesize", ctx -> {
            String gameType = ctx.formParam("gameType");
            int QueueSize = PLATFORM_CORE.getMatchmakingQueueSize(gameType);
            ctx.result(String.valueOf(QueueSize));
        });

        // Get Matchmaking Last Type
        app.post("/getmatchmakinglastmatchtype", ctx -> {
            String gameType = ctx.formParam("gameType");
            String LastMatchType = PLATFORM_CORE.getMatchmakingLastMatchType(gameType);
            ctx.result(String.valueOf(LastMatchType));
        });

        // Login
        app.post("/authenticate", ctx -> {
            String username = ctx.formParam("username");
            String password = ctx.formParam("password");

            boolean success = PLATFORM_CORE.authenticate(username, password);
            ctx.result(String.valueOf(success));
        });

        // Join Queue
        app.put("/joinqueue", ctx -> {
            String playerid = ctx.formParam("playerid");
            String gametype = ctx.formParam("gametype");

            PLATFORM_CORE.joinQueue(playerid,gametype);
            ctx.result("OK");
        });

        // Get Session ID
        app.get("/getsessionid", ctx -> {
            int playerid = Integer.parseInt(Objects.requireNonNull(ctx.queryParam("playerid")));
            String SessionID = PLATFORM_CORE.GetSessionIDByPlayer(playerid);
            ctx.result(SessionID == null ? "" : SessionID);
        });

        app.put("/submitmove", ctx -> {
            String SessionId = ctx.formParam("sessionid");
            String playerid = ctx.formParam("playerid");
            String Move = ctx.formParam("move");
            PLATFORM_CORE.submitMove(SessionId,playerid,Move);
            ctx.result("OK");
        });

        app.put("/leavequeue", ctx -> {
            String gametype = ctx.formParam("gametype");
            String playerid = ctx.formParam("playerid");
            PLATFORM_CORE.LeaveQueue(playerid,gametype);
        });

        app.get("/getstate", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String state = PLATFORM_CORE.getGameStateInfo(SessionID);
            ctx.result(state);
        });

        app.get("/getcurrentturn", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String state = PLATFORM_CORE.getCurrentTurn(SessionID);
            ctx.result(state);
        });

        app.get("/getwinnerid", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String state = PLATFORM_CORE.getWinnerID(SessionID);
            ctx.result(state);
        });

        app.get("/getplayers", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String state = PLATFORM_CORE.getPlayers(SessionID);
            ctx.result(state);
        });

        // End Game Session
        app.delete("/endsession", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            PLATFORM_CORE.endSession(SessionID);
            ctx.result("OK");
        });

        // Send Chat Message
        app.put("/sendchat", ctx -> {
            String SessionID = ctx.formParam("sessionid");
            int PlayerID = Integer.parseInt(ctx.formParam("playerid"));
            String Message = ctx.formParam("message");
            PLATFORM_CORE.sendChatMessage(SessionID, PlayerID, Message);
            ctx.result("OK");
        });

        // Get Chat Messages
        app.get("/getchat", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String messages = PLATFORM_CORE.getChatMessages(SessionID);
            ctx.result(messages);
        });

        // Returns game type for a session so lobby can reopen
        app.get("/getgametype", ctx -> {
            String sessionID = ctx.queryParam("sessionid");
            String gameType = PLATFORM_CORE.getGameType(sessionID);
            ctx.result(gameType == null ? "" : gameType);
        });

        // Returns current quit status for a player in a session
        app.get("/getquitstatus", ctx -> {
            String sessionID = ctx.queryParam("sessionid");
            String playerID = ctx.queryParam("playerid");
            String status = PLATFORM_CORE.getQuitStatus(sessionID, playerID);
            ctx.result(status == null ? "NONE" : status);
        });

        // Marks session as pending quit for player who left the game page
        app.put("/requestquit", ctx -> {
            String sessionID = ctx.formParam("sessionid");
            String playerID = ctx.formParam("playerid");
            boolean success = PLATFORM_CORE.requestQuit(sessionID, playerID);
            ctx.result(success ? "OK" : "FAIL");
        });

        // Resumes session that was previously marked as pending quit
        app.put("/resumequit", ctx -> {
            String sessionID = ctx.formParam("sessionid");
            String playerID = ctx.formParam("playerid");
            boolean success = PLATFORM_CORE.resumeQuit(sessionID, playerID);
            ctx.result(success ? "OK" : "FAIL");
        });

        // The quitter forfeits and the other player is the winner
        app.put("/dismissquit", ctx -> {
            String sessionID = ctx.formParam("sessionid");
            String playerID = ctx.formParam("playerid");
            boolean success = PLATFORM_CORE.dismissQuit(sessionID, playerID);
            ctx.result(success ? "OK" : "FAIL");
        });


        // Send Global Lobby Chat Message
        app.put("/sendlobbychat", ctx -> {
            try {
                int PlayerID = Integer.parseInt(ctx.formParam("playerid"));
                String Message = ctx.formParam("message");
                System.out.println("[Server] Received lobby chat: PlayerID=" + PlayerID + ", Message='" + Message + "'");
                PLATFORM_CORE.sendGlobalLobbyChatMessage(PlayerID, Message);
                System.out.println("[Server] Chat message stored successfully");
                ctx.result("OK");
            } catch (Exception e) {
                System.err.println("[Server] Error handling lobby chat: " + e.getMessage());
                e.printStackTrace();
                ctx.result("ERROR");
            }
        });

        // Get Global Lobby Chat Messages
        app.get("/getlobbychat", ctx -> {
            String messages = PLATFORM_CORE.getGlobalLobbyChatMessages();
            ctx.result(messages);
        });

        // Update Account Settings
        app.put("/updateaccount", ctx -> {
            String playerid = ctx.formParam("playerid");
            String field = ctx.formParam("field");
            String value = ctx.formParam("value");

            if (playerid == null || field == null || value == null) {
                ctx.result("InvalidInput");
                return;
            }

            String result = PLATFORM_CORE.updateAccount(playerid, field, value);
            ctx.result(result);
        });

    }
}