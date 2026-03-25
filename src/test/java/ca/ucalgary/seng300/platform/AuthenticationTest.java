package ca.ucalgary.seng300.platform;

import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.domain.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void emptyUsernameRegister_null() {
        assertNull(authenticationService.register("", "password123"));
    }

    @Test
    void nullUsernameRegister_null() {
        assertNull(authenticationService.register(null,"password123"));
    }

    @Test
    void usernameTooShort_null() {
        assertNull(authenticationService.register("al","password123"));
    }

    @Test
    void username3Chars_returnsPlayer() {
        Player player = authenticationService.register("ali","password123");
        assertNotNull(player);
        assertEquals("ali", player.getUsername());
        assertEquals("password123", player.getPassword());
    }

    @Test
    void usernameTooLong_null() {
        assertNull(authenticationService.register("aliceisthesmartest","password123"));
    }

    @Test
    void username15Chars_returnsPlayer() {
        Player player = authenticationService.register("aliceisverycool","password123");
        assertNotNull(player);
        assertEquals("aliceisverycool", player.getUsername());
        assertEquals("password123", player.getPassword());
    }

    @Test
    void usernameWithInvalidChar_null() {
        assertNull(authenticationService.register("ali!ce","password123"));
    }

    @Test
    void usernameWithDot_returnsPlayer() {
        Player player = authenticationService.register("alice.","password123");
        assertNotNull(player);
        assertEquals("alice.", player.getUsername());
        assertEquals("password123", player.getPassword());

    }

    @Test
    void usernameWithUnderscore_returnsPlayer() {
        Player player = authenticationService.register("al_ice","password123");
        assertNotNull(player);
        assertEquals("al_ice", player.getUsername());
        assertEquals("password123", player.getPassword());

    }

    @Test
    void usernameWithHyphen_returnsPlayer() {
        Player player = authenticationService.register("a-lice","password123");
        assertNotNull(player);
        assertEquals("a-lice", player.getUsername());
        assertEquals("password123", player.getPassword());
    }

    @Test
    void emptyPasswordRegister_null() {
        assertNull(authenticationService.register("alice",""));
    }

    @Test
    void nullPasswordRegister_null() {
        assertNull(authenticationService.register("alice",null));
    }

    @Test
    void passwordTooShort_null() {
        assertNull(authenticationService.register("alice","a2$34"));
    }

    @Test
    void password6Chars_returnsPlayer() {
        Player player = authenticationService.register("alice","PASS#2");
        assertNotNull(player);
        assertEquals("alice", player.getUsername());
        assertEquals("PASS#2", player.getPassword());
    }

    @Test
    void passwordTooLong_null() {
        assertNull(authenticationService.register("alice","A1b2c3d4E5f6.#g7h8"));
    }

    @Test
    void password15Chars_returnsPlayer() {
        Player player = authenticationService.register("alice","thisismyPass1.3");
        assertNotNull(player);
        assertEquals("alice", player.getUsername());
        assertEquals("thisismyPass1.3", player.getPassword());
    }

    @Test
    void passwordNoLetter_null() {
        assertNull(authenticationService.register("alice","123+4]56"));
    }

    @Test
    void passwordNoNumber_null() {
        assertNull(authenticationService.register("alice","thisisalice"));
    }

    @Test
    void passwordInvalidASCIILessThan32_null() {
        assertNull(authenticationService.register("alice","a1\u0008bcde"));
    }

    @Test
    void passwordInvalidASCIIGreaterThan126_null() {
        assertNull(authenticationService.register("alice","12Š123a"));
    }

    @Test
    void successfulRegistration_returnsPlayer() {
        Player player = authenticationService.register("AliceandBob","My@PASS63word");
        assertNotNull(player);
        assertEquals("AliceandBob", player.getUsername());
        assertEquals("My@PASS63word", player.getPassword());
    }

    @Test
    void usernameAlreadyExists_null() {
        authenticationService.register("Alice","$pass%w1ord.");
        assertNull(authenticationService.register("Alice","th1s1smyp4$$w0rd"));
    }

    @Test
    void caseInsensitiveUsernameAlreadyExists_null() {
        authenticationService.register("aLice","$pass%w1ord.");
        assertNull(authenticationService.register("ALICE","th1s1smyp4$$w0rd"));
    }


    // --- login ---

        // null username
    @Test
    void nullUsernameLogin_null() {
        assertNull(authenticationService.login(null,"password123"));
    }

        // empty username
    @Test
    void emptyUsernameLogin_null() {
        assertNull(authenticationService.login("", "password123"));
    }

        // empty password
    @Test
    void emptyPasswordLogin_null() {
            assertNull(authenticationService.login("alice",""));
    }

        // null password
    @Test
    void nullPasswordLogin_null() {
            assertNull(authenticationService.login("alice",null));
    }

        // username DNE
    @Test
    void usernameDNE_null() {
        assertNull(authenticationService.login("alice","password123"));
    }
        // wrong password
    @Test
    void wrongPassword_null() throws Exception {
        assertNull(authenticationService.login("CoolPenguin","123ab9"));
    }

    // **can't test with JSON made here since filepath is hardcoded in AuthenticationService

        // correct credentials returns player

        // case-insensitive username


    // --- logout ---

        // null player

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
