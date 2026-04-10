package ca.ucalgary.seng300.app;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.service.RegistrationStatus;
import java.util.Objects;
import io.javalin.Javalin;

/**
 * Primary class responsible for hosting the platform network
 * Note: ServerApp should be executed first in order to create the network
 * @version 1.1
 */

public class ServerApp {
    private static final PlatformCore PLATFORM_CORE = new PlatformCore();;

    /**
     * Primary method for starting a new server (i.e. networking)
     * @param args arguments entered via the terminal or a configuration
     */
    public static void main(String[] args) {
        PLATFORM_CORE.initialize();

        // Create server instance
        Javalin app = Javalin.create().start(3000);
        app.get("/", ctx -> ctx.result("Server is running"));

        // Account registration
        app.post("/register", ctx -> {
            String username = ctx.formParam("username");
            String password = ctx.formParam("password");
            RegistrationStatus status = PLATFORM_CORE.register(username,password);
            if (status == RegistrationStatus.SUCCESS) {
                ctx.status(201).result("SUCCESS");
            } else {
                ctx.status(400).result(status.name());
            }
        });

        // Account login
        app.post("/authenticate", ctx -> {
            String username = ctx.formParam("username");
            String password = ctx.formParam("password");
            boolean success = PLATFORM_CORE.authenticate(username, password);
            ctx.result(String.valueOf(success));
        });

        // Update account settings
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

        // Join queue
        app.put("/joinqueue", ctx -> {
            String playerid = ctx.formParam("playerid");
            String gametype = ctx.formParam("gametype");
            PLATFORM_CORE.joinQueue(playerid,gametype);
            ctx.result("OK");
        });

        // Leave queue
        app.put("/leavequeue", ctx -> {
            String gametype = ctx.formParam("gametype");
            String playerid = ctx.formParam("playerid");
            PLATFORM_CORE.LeaveQueue(playerid,gametype);
        });

        // Submit player move
        app.put("/submitmove", ctx -> {
            String SessionId = ctx.formParam("sessionid");
            String playerid = ctx.formParam("playerid");
            String Move = ctx.formParam("move");
            PLATFORM_CORE.submitMove(SessionId,playerid,Move);
            ctx.result("OK");
        });

        // End game session
        app.delete("/endsession", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            PLATFORM_CORE.endSession(SessionID);
            ctx.result("OK");
        });

        // Queue size indicator
        app.post("/getmatchmakingqueuesize", ctx -> {
            String gameType = ctx.formParam("gameType");
            int QueueSize = PLATFORM_CORE.getMatchmakingQueueSize(gameType);
            ctx.result(String.valueOf(QueueSize));
        });

        // Get matchmaking last type
        app.post("/getmatchmakinglastmatchtype", ctx -> {
            String gameType = ctx.formParam("gameType");
            String LastMatchType = PLATFORM_CORE.getMatchmakingLastMatchType(gameType);
            ctx.result(String.valueOf(LastMatchType));
        });

        // Get session ID
        app.get("/getsessionid", ctx -> {
            int playerid = Integer.parseInt(Objects.requireNonNull(ctx.queryParam("playerid")));
            String SessionID = PLATFORM_CORE.GetSessionIDByPlayer(playerid);
            ctx.result(SessionID == null ? "" : SessionID);
        });

        // Get current game state
        app.get("/getstate", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String state = PLATFORM_CORE.getGameStateInfo(SessionID);
            ctx.result(state);
        });

        // Get current player turn
        app.get("/getcurrentturn", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String state = PLATFORM_CORE.getCurrentTurn(SessionID);
            ctx.result(state);
        });

        // Get current winner ID
        app.get("/getwinnerid", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String state = PLATFORM_CORE.getWinnerID(SessionID);
            ctx.result(state);
        });

        // Get players in session
        app.get("/getplayers", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String state = PLATFORM_CORE.getPlayers(SessionID);
            ctx.result(state);
        });

        // Returns game type for a session so lobby can reopen
        app.get("/getgametype", ctx -> {
            String sessionID = ctx.queryParam("sessionid");
            String gameType = PLATFORM_CORE.getGameType(sessionID);
            ctx.result(gameType == null ? "" : gameType);
        });

        // Get chat messages
        app.get("/getchat", ctx -> {
            String SessionID = ctx.queryParam("sessionid");
            String messages = PLATFORM_CORE.getChatMessages(SessionID);
            ctx.result(messages);
        });

        // Get global lobby chat messages
        app.get("/getlobbychat", ctx -> {
            String messages = PLATFORM_CORE.getGlobalLobbyChatMessages();
            ctx.result(messages);
        });

        // Send chat message
        app.put("/sendchat", ctx -> {
            String SessionID = ctx.formParam("sessionid");
            int PlayerID = Integer.parseInt(ctx.formParam("playerid"));
            String Message = ctx.formParam("message");
            PLATFORM_CORE.sendChatMessage(SessionID, PlayerID, Message);
            ctx.result("OK");
        });

        // Send global lobby chat message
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
    }

    /**
     * Getter method for platform core
     * @return the current platform core
     */
    public static PlatformCore getPlatformCore() {
        return PLATFORM_CORE;
    }
}