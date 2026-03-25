package ca.ucalgary.seng300.platform;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.AuthenticationService;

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
        Player player = authenticationService.register("alice_1", "password123");
        assertNotNull(player);
        assertEquals("alice_1", player.getUsername());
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
        Player player = authenticationService.register("alice_1", "Pass1@#");
        assertNotNull(player);
        assertEquals("alice_1", player.getUsername());
        assertEquals("Pass1@#", player.getPassword());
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
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        assertNull(authenticationService.login("alice_1", "wrongpass"));
    }

    @Test
    void loginSuccessful() throws Exception {
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        String sessionId = authenticationService.login("alice_1", "pass1A$");
        assertNotNull(sessionId);
    }

    @Test
    void loginCaseInsensitive() throws Exception {
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        String sessionId = authenticationService.login("ALICE_1", "pass1A$");
        assertNotNull(sessionId);
    }

    @Test
    void loginMultipleUsersIndependently() throws Exception {
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        String session1 = authenticationService.login("alice_1", "pass1A$");
        String session2 = authenticationService.login("bob_2", "pass2B$");
        assertNotNull(session1);
        assertNotNull(session2);
    }


    // --- logout ---

    @Test
    void logoutNullOrInvalidSession_safe() {
        authenticationService.logout(null);
        authenticationService.logout("invalid_session");
    }

    @Test
    void logoutValidSession() throws Exception {
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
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
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        String sessionId = authenticationService.login("alice_1", "pass1A$");
        Player player = authenticationService.getPlayerBySession(sessionId);
        assertTrue(authenticationService.isAuthenticated(player));
    }

    @Test
    void isAuthenticatedAfterLogout_false() throws Exception {
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        String sessionId = authenticationService.login("alice_1", "pass1A$");
        Player player = authenticationService.getPlayerBySession(sessionId);
        
        authenticationService.logout(sessionId);
        assertFalse(authenticationService.isAuthenticated(player));
    }


    // --- authenticateFromAuthDatabase ---

    @Test
    void authenticateFromDbNullOrEmptyParams_false() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertFalse(authenticationService.authenticateFromAuthDatabase(null, "pass", authPath));
        assertFalse(authenticationService.authenticateFromAuthDatabase("user", null, authPath));
        assertFalse(authenticationService.authenticateFromAuthDatabase("", "pass", authPath));
        assertFalse(authenticationService.authenticateFromAuthDatabase("user", "", authPath));
    }

    @Test
    void authenticateFromDbWrongUsername_false() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertFalse(authenticationService.authenticateFromAuthDatabase("wrong_user", "pass1A$", authPath));
    }

    @Test
    void authenticateFromDbWrongPassword_false() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertFalse(authenticationService.authenticateFromAuthDatabase("alice_1", "wrongpass", authPath));
    }

    @Test
    void authenticateFromDbCorrect_true() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertTrue(authenticationService.authenticateFromAuthDatabase("alice_1", "pass1A$", authPath));
    }

    @Test
    void authenticateFromDbCaseInsensitive_true() throws Exception {
        String authPath = createAuthFileWithUsers();
        assertTrue(authenticationService.authenticateFromAuthDatabase("ALICE_1", "pass1A$", authPath));
    }

    @Test
    void authenticateFromDbInvalidPath_false() {
        assertFalse(authenticationService.authenticateFromAuthDatabase("alice_1", "pass1A$", "/invalid/path.json"));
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
        assertTrue(authenticationService.authenticateFromAuthDatabase("new_user", "Pass123", authPath));
    }


    // --- integration ---

    @Test
    void addCredentialThenLoginSuccessful() throws Exception {
        String authPath = createEmptyAuthFile();
        authenticationService.setAuthDatabaseFilePath(authPath);
        
        authenticationService.addCredentialToAuthDatabase(200, "new_user", "Pass1234", authPath);
        String sessionId = authenticationService.login("new_user", "Pass1234");
        assertNotNull(sessionId);
    }

    @Test
    void loginLogoutLoginAgain() throws Exception {
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        
        String sessionId1 = authenticationService.login("alice_1", "pass1A$");
        Player player = authenticationService.getPlayerBySession(sessionId1);
        assertTrue(authenticationService.isAuthenticated(player));
        
        authenticationService.logout(sessionId1);
        assertFalse(authenticationService.isAuthenticated(player));
        
        String sessionId2 = authenticationService.login("alice_1", "pass1A$");
        Player player2 = authenticationService.getPlayerBySession(sessionId2);
        assertTrue(authenticationService.isAuthenticated(player2));
    }

    @Test
    void multipleUsersLoginIndependently() throws Exception {
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        
        String sessionId1 = authenticationService.login("alice_1", "pass1A$");
        String sessionId2 = authenticationService.login("bob_2", "pass2B$");
        String sessionId3 = authenticationService.login("charlie_3", "pass3C$");
        
        Player p1 = authenticationService.getPlayerBySession(sessionId1);
        Player p2 = authenticationService.getPlayerBySession(sessionId2);
        Player p3 = authenticationService.getPlayerBySession(sessionId3);
        
        assertTrue(authenticationService.isAuthenticated(p1));
        assertTrue(authenticationService.isAuthenticated(p2));
        assertTrue(authenticationService.isAuthenticated(p3));
    }

    @Test
    void sequentialOperationsComplexWorkflow() throws Exception {
        String authPath = createAuthFileWithUsers();
        authenticationService.setAuthDatabaseFilePath(authPath);
        
        // Login first user
        String session1 = authenticationService.login("alice_1", "pass1A$");
        Player p1 = authenticationService.getPlayerBySession(session1);
        assertTrue(authenticationService.isAuthenticated(p1));
        
        // Add new user and login
        authenticationService.addCredentialToAuthDatabase(300, "new_user_1", "NewPass999", authPath);
        String session2 = authenticationService.login("new_user_1", "NewPass999");
        Player p2 = authenticationService.getPlayerBySession(session2);
        
        // Both authenticated
        assertTrue(authenticationService.isAuthenticated(p1));
        assertTrue(authenticationService.isAuthenticated(p2));
        
        // Logout first
        authenticationService.logout(session1);
        assertFalse(authenticationService.isAuthenticated(p1));
        assertTrue(authenticationService.isAuthenticated(p2));
    }

}
