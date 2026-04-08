package ca.ucalgary.seng300.platform;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.ucalgary.seng300.app.ServerApp;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.service.PlayerDataStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.AuthenticationService;

public class AuthenticationTest {

    @TempDir
    Path tempDir;

    private AuthenticationService authenticationService;
    private PlatformCore platformCore;

    // Empty AuthDatabase JSON to test against
    private String createEmptyAuthFile() throws Exception {
        File file = tempDir.resolve("auth.json").toFile();
        Files.writeString(file.toPath(), """
                        { "credentials": [] }
                        """
        );
        return file.getAbsolutePath();
    }

    // Empty PlayerDatabase JSON to test against
    private String createEmptyPlayerFile() throws Exception {
        File file = tempDir.resolve("players.json").toFile();
        Files.writeString(file.toPath(), """
                        { "players": [] }
                        """
        );
        return file.getAbsolutePath();
    }

    // Multi-user AuthDatabase JSON for comprehensive testing
    private String createAuthFileWithUsers() throws Exception {
        File file = tempDir.resolve("auth.json").toFile();
        Files.writeString(file.toPath(), """
                        {
                          "credentials": [
                            {
                              "playerId": 100,
                              "username": "alice_1",
                              "hashedPassword": "pass1A$"
                            },
                            {
                              "playerId": 101,
                              "username": "bob_2",
                              "hashedPassword": "pass2B$"
                            },
                            {
                              "playerId": 102,
                              "username": "charlie_3",
                              "hashedPassword": "pass3C$"
                            }
                          ]
                        }
                        """
        );
        return file.getAbsolutePath();
    }

    private PlatformCore buildCore(String playerFilePath, String authFilePath) {
        platformCore = ServerApp.getPlatformCore();
        platformCore.setAuthenticationDatabasePath(authFilePath);
        platformCore.setPlayerDatabasePath(playerFilePath);
        platformCore.initialize();
        return platformCore;
    }

    // New instance of AuthenticationService for each test
    @BeforeEach
    void setup() throws Exception {
        platformCore = buildCore(createEmptyPlayerFile(), createEmptyAuthFile()); // can change auth file by using buildCore again in whichever tests that need to
        authenticationService = platformCore.getAuthenticationService();
    }

    // reset player/auth database filepath after each test and removes all players
    @AfterEach
    void teardown() throws IOException {
        PlayerDataStore.getAllPlayers().clear();
        platformCore = ServerApp.getPlatformCore();
        platformCore.setAuthenticationDatabasePath("src/main/java/ca/ucalgary/seng300/data/AuthDatabase.json");
        platformCore.setPlayerDatabasePath("src/main/java/ca/ucalgary/seng300/data/PlayerDatabase.json");
    }

    // --- register ---

    @Test
    void registerNullOrEmptyUsername_invalid() {
        assertNull(authenticationService.register("", "password123"));
        assertNull(authenticationService.register(null, "password123"));
    }

    @Test
    void registerUsernameTooShort_invalid() {
        assertNull(authenticationService.register("ab1", "password123"));
    }

    @Test
    void registerUsernameStartsWithNumber_invalid() {
        assertNull(authenticationService.register("1abc", "password123"));
    }

    @Test
    void registerUsernameMissingLetter_invalid() {
        assertNull(authenticationService.register("_123", "password123"));
    }

    @Test
    void registerUsernameInvalidSymbol_invalid() {
        assertNull(authenticationService.register("ab.cd", "password123"));
    }

    @Test
    void registerValidUsernameLettersOnly() {
        Player player = authenticationService.register("alice", "password123");
        assertNotNull(player);
        assertEquals("alice", player.getUsername());
    }

    @Test
    void registerValidUsernameWithUnderscoreAndNumber() {
        Player player = authenticationService.register("alice_12", "password123");
        assertNotNull(player);
        assertEquals("alice_12", player.getUsername());
    }

    @Test
    void registerNullOrEmptyPassword_invalid() {
        assertNull(authenticationService.register("alice", ""));
        assertNull(authenticationService.register("alice", null));
    }

    @Test
    void registerPasswordTooShort_invalid() {
        assertNull(authenticationService.register("alice_1", "pass1"));
    }

    @Test
    void registerPasswordTooLong_invalid() {
        assertNull(authenticationService.register("alice_1", "A1bcdefghijklmnopqrs2t"));
    }

    @Test
    void registerPasswordMissingLetter_invalid() {
        assertNull(authenticationService.register("alice_1", "123456"));
    }

    @Test
    void registerPasswordMissingNumber_invalid() {
        assertNull(authenticationService.register("alice_1", "abcdefgh"));
    }

    @Test
    void registerPasswordWithSpace_invalid() {
        assertNull(authenticationService.register("alice_1", "pass word1"));
    }

    @Test
    void registerSuccessful() {
        Player player = authenticationService.register("alice_2", "Pass1@#");
        assertNotNull(player);
        assertEquals("alice_2", player.getUsername());
    }

    @Test
    void registerDuplicateUsername_invalid() {
        authenticationService.register("alice_1", "Pass123");
        assertNull(authenticationService.register("alice_1", "NewPass456"));
    }

    @Test
    void registerCaseInsensitiveDuplicate_invalid() {
        authenticationService.register("alice_1", "Pass123");
        assertNull(authenticationService.register("ALICE_1", "NewPass456"));
    }


    // --- login ---

    @Test
    void loginNullOrEmptyCredentials_invalid() {
        assertNull(authenticationService.login(null, "pass"));
        assertNull(authenticationService.login("user", null));
        assertNull(authenticationService.login("", "pass"));
        assertNull(authenticationService.login("user", ""));
    }

    @Test
    void loginUserNotExist_invalid() {
        assertNull(authenticationService.login("nonexistent", "pass123"));
    }

    @Test
    void loginWrongPassword_invalid() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        assertNull(authenticationService.login("alice_1", "wrongpass"));
    }

    @Test
    void loginSuccessful() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        String sessionId = authenticationService.login("alice_1", "pass1A$");
        assertNotNull(sessionId);
    }

    @Test
    void loginCaseInsensitive() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        String sessionId = authenticationService.login("ALICE_1", "pass1A$");
        assertNotNull(sessionId);
    }

    // --- logout ---

    @Test
    void logoutNullOrInvalidSession_safe() {
        authenticationService.logout(null);
        authenticationService.logout("invalid_session");
    }

    @Test
    void logoutValidSession() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        String sessionId = authenticationService.login("alice_1", "pass1A$");

        Player player = authenticationService.getPlayerBySession(sessionId);
        assertTrue(authenticationService.isAuthenticated(player));

        authenticationService.logout(sessionId);
        assertFalse(authenticationService.isSessionActive(sessionId));
    }


    // --- isAuthenticated ---

    @Test
    void isAuthenticatedPlayerNeverLoggedIn_false() {
        Player player = authenticationService.register("alice_1", "Pass123");
        assertFalse(authenticationService.isAuthenticated(player));
    }

    @Test
    void isAuthenticatedAfterLogin_true() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        String sessionId = authenticationService.login("alice_1", "pass1A$");
        Player player = authenticationService.getPlayerBySession(sessionId);
        assertTrue(authenticationService.isAuthenticated(player));
    }

    @Test
    void isAuthenticatedAfterLogout_false() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        String sessionId = authenticationService.login("alice_1", "pass1A$");
        Player player = authenticationService.getPlayerBySession(sessionId);

        authenticationService.logout(sessionId);
        assertFalse(authenticationService.isAuthenticated(player));
    }


    // --- authenticateFromAuthDatabase ---

    @Test
    void authenticateFromDbNullOrEmptyParams_false() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        assertFalse(authenticationService.authenticateFromAuthDatabase(null, "pass"));
        assertFalse(authenticationService.authenticateFromAuthDatabase("user", null));
        assertFalse(authenticationService.authenticateFromAuthDatabase("", "pass"));
        assertFalse(authenticationService.authenticateFromAuthDatabase("user", ""));
    }

    @Test
    void authenticateFromDbWrongUsername_false() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        assertFalse(authenticationService.authenticateFromAuthDatabase("wrong_user", "pass1A$"));
    }

    @Test
    void authenticateFromDbWrongPassword_false() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        assertFalse(authenticationService.authenticateFromAuthDatabase("alice_1", "wrongpass"));
    }

    @Test
    void authenticateFromDbCorrect_true() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        assertTrue(authenticationService.authenticateFromAuthDatabase("alice_1", "pass1A$"));
    }

    @Test
    void authenticateFromDbCaseInsensitive_true() throws Exception {
        buildCore(createEmptyPlayerFile(), createAuthFileWithUsers());
        assertTrue(authenticationService.authenticateFromAuthDatabase("ALICE_1", "pass1A$"));
    }

    @Test
    void authenticateFromDbInvalidPath_false() {
        assertFalse(authenticationService.authenticateFromAuthDatabase("alice_1", "pass1A$"));
    }


    // --- credentialExistsInAuthDatabase ---

    @Test
    void credentialExistsNullOrEmpty_false() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertFalse(authenticationService.credentialExistsInAuthDatabase(null, authPath));
        assertFalse(authenticationService.credentialExistsInAuthDatabase("", authPath));
    }

    @Test
    void credentialExistsNotFound_false() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertFalse(authenticationService.credentialExistsInAuthDatabase("nonexistent", authPath));
    }

    @Test
    void credentialExistsFound_true() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertTrue(authenticationService.credentialExistsInAuthDatabase("alice_1", authPath));
    }

    @Test
    void credentialExistsCaseInsensitive_true() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertTrue(authenticationService.credentialExistsInAuthDatabase("ALICE_1", authPath));
    }

    @Test
    void credentialExistsInvalidPath_false() {
        assertFalse(authenticationService.credentialExistsInAuthDatabase("alice_1", "/invalid/path.json"));
    }


    // --- addCredentialToAuthDatabase ---

    @Test
    void addCredentialNullOrEmpty_false() throws Exception {
        String authPath = createEmptyAuthFile();
        assertFalse(authenticationService.addCredentialToAuthDatabase(100, null, "pass", authPath));
        assertFalse(authenticationService.addCredentialToAuthDatabase(100, "user", null, authPath));
        assertFalse(authenticationService.addCredentialToAuthDatabase(100, "", "pass", authPath));
        assertFalse(authenticationService.addCredentialToAuthDatabase(100, "user", "", authPath));
    }

    @Test
    void addCredentialDuplicate_false() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertFalse(authenticationService.addCredentialToAuthDatabase(150, "alice_1", "newpass", authPath));
    }

    @Test
    void addCredentialSuccessful_true() throws Exception {
        String authPath = createEmptyAuthFile();
        assertTrue(authenticationService.addCredentialToAuthDatabase(200, "new_user", "Pass123", authPath));
    }

    @Test
    void addCredentialThenVerifyExists() throws Exception {
        String authPath = createEmptyAuthFile();
        authenticationService.addCredentialToAuthDatabase(200, "new_user", "Pass123", authPath);
        assertTrue(authenticationService.credentialExistsInAuthDatabase("new_user", authPath));
    }

    @Test
    void addCredentialThenAuthenticate() throws Exception {
        String authPath = createEmptyAuthFile();
        authenticationService.addCredentialToAuthDatabase(200, "new_user", "Pass123", authPath);
        assertTrue(authenticationService.authenticateFromAuthDatabase("new_user", "Pass123"));
    }

}