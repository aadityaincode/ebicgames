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

    // --- register ---

        // empty username

        // null username

        // username too short (<3 chars)

        // username exactly 3 chars

        // username too long (>15 chars)

        // username exactly 15 chars

        // invalid chars (other than .,_,-)

        // valid special chars (.,_,-)

        // empty password

        // null password

        // password too short (<6 chars)

        // password exactly 6 chars

        // password too long (>15 chars)

        // password exactly 15 chars

        // password invalid; a number and no letter

        // password invalid; a letter and no number

        // password invalid, with ASCII char <32 or >126

        // successful registration returns player with correct username/password

        // username already exists (exact username)

        // case-insensitive username


    // --- login ---

        // null username

        // empty username

        // null password

        // empty password

        // username DNE

        // wrong password

        // correct credentials returns player

        // case-insensitive username


    // --- logout ---

        // null player

        // player not authenticated

        // player is logged out successfully


    // --- isAuthenticated ---

        // log in

        // player never logged in

        // log in then log out


    // --- authenticateFromAuthDatabase ---

        // null username

        // empty username

        // null password

        // empty password

        // different username

        // same username, same password

        // case-insensitive same username, same password

        // different username, same password

        // same username, different password

        // invalid file path


    // --- credentialExistsInAuthDatabase ---

        // null username

        // empty username

        // username exists

        // username DNE

        // case-insensitive username

        // invalid file path to JSON


    // --- addCredentialToAuthDatabase ---

        // null username

        // empty username

        // null password

        // empty password

        // duplicated username rejected

        // success returns true

        // invalid file path

        // credential stays after (call credentialExists after to verify)


    // --- interactions ---

        // add credential then authenticate

        // add credential (credential should exist)

        // login, logout, then login again and check authentication

        // add 2 users to AuthDatabase then authenticate (should be independent)


}
