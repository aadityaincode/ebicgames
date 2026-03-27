package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.NotificationService;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class MatchmakingFlowTest {
    private PlatformCore platformCore;
    private boolean navigatedToLobby;
    private AuthenticationService authenticationService;

    @TempDir
    Path tempDir;

    private String createEmptyAuthFile() throws Exception {
        File file = tempDir.resolve("auth.json").toFile();
        Files.writeString(file.toPath(), """
                { "credentials": [] }
                """);
        return file.getAbsolutePath();
    }

    private String createAuthFileWithUser(String username, String password) throws Exception {
        File file = tempDir.resolve("auth.json").toFile();
        Files.writeString(file.toPath(), """
                {
                  "credentials": [
                    {
                      "playerId": 101,
                      "username": "%s",
                      "hashedPassword": "%s"
                    }
                  ]
                }
                """.formatted(username, password));
        return file.getAbsolutePath();
    }

    private PlatformCore buildCore(String authFilePath) {
        authenticationService = new AuthenticationService();
        authenticationService.setAuthDatabaseFilePath(authFilePath);
        return new PlatformCore(
                authenticationService,
                new GameSessionManager(),
                new NotificationService(),
                new PlatformSessionManager()
        );
    }
}
