package ca.ucalgary.seng300.platform;

import ca.ucalgary.seng300.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class AuthenticationTest {

    @TempDir
    Path tempDir;

    private AuthenticationService authenticationService;

    // New instance of AuthenticationService for each test
    @BeforeEach
    void setup() {
        authenticationService = new AuthenticationService();
    }

    // Empty AuthDatabase JSON to test against
    private String createEmptyAuthFile() throws Exception {
        File file = tempDir.resolve("auth.json").toFile();
        Files.writeString(file.toPath(), """
                        { "credentials": [] }
                        """
                );
        return file.getAbsolutePath();
    }

    // Pre-populated AuthDatabase JSON to test against
    private String createAuthFileWithUser() throws Exception {
        File file = tempDir.resolve("auth.json").toFile();
        Files.writeString(file.toPath(), """
                        {
                          "credentials": [
                            {
                              "playerId": 108,
                              "username": "CoolPenguin",
                              "hashedPassword": "123ab9"
                            },
                            {
                              "playerId": 109,
                              "username": "lawfulreindeer",
                              "hashedPassword": "8.436oPp"
                            }
                          ]
                        }
                        """
        );
        return file.getAbsolutePath();
    }
}
