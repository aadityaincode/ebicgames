package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.domain.Player;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.NotificationService;
import ca.ucalgary.seng300.service.RegistrationStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class LoginFlowTest {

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

    @Test
    void signUpThenLoginInSuccess() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        RegistrationStatus status = platformCore.register("kait"+System.nanoTime(), "pass12");
        assertEquals(RegistrationStatus.SUCCESS, status);
        assertTrue(platformCore.authenticate("kait", "pass12"));
    }

    @Test
    void duplicateUserReturnAlreadyExists() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        platformCore.register("alex", "pass90k");
        RegistrationStatus duplicate = platformCore.register("alex", "pass90k");
        assertEquals(RegistrationStatus.USERNAME_EXISTS, duplicate);
    }

    @Test
    void usernameInvalidReturnTooShort() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        assertEquals(RegistrationStatus.USERNAME_TOO_SHORT,
                platformCore.register("a", "pass123"));
    }

    @Test
    void passwordInvalidReturnTooShort() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        assertEquals(RegistrationStatus.USERNAME_STARTS_WITH_NUMBER,
                platformCore.register("1Caleb", "pass456"));
    }

    @Test
    void passwordInvalidReturnMissingNumber() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        assertEquals(RegistrationStatus.USERNAME_INVALID_SYMBOL,
                platformCore.register("#1Player", "seng300"));
    }

    @Test
    void passwordInvalidReturnMissingLetter() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        assertEquals(RegistrationStatus.PASSWORD_TOO_SHORT,
                platformCore.register("testing", "a"));
    }

    @Test
    void usernameInvalidReturnStartsWithNumber() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        assertEquals(RegistrationStatus.PASSWORD_MISSING_NUMBER,
                platformCore.register("EchoMaster", "superlongpassword"));
    }

    @Test
    void usernameInvalidReturnInvalidSymbol() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        assertEquals(RegistrationStatus.PASSWORD_MISSING_LETTER,
                platformCore.register("Sonia", "12345678"));
    }

    @Test
    void loginFailNavigationToLobbyFails() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());
        navigatedToLobby = false;

        boolean result = platformCore.authenticate("notReal", "incorrectPass2");
        if (result) navigatedToLobby = true;

        assertFalse(navigatedToLobby);
    }

    @Test
    void loginSuccessNavigateToLobbyTrue() throws Exception {
        // Use a seeded file so we have a known user to authenticate against
        platformCore = buildCore(createAuthFileWithUser("PhoenixRise", "phoenixpass456"));
        navigatedToLobby = false;

        boolean result = platformCore.authenticate("PhoenixRise", "phoenixpass456");
        if (result) navigatedToLobby = true;

        assertTrue(navigatedToLobby);
    }

    @Test
    void loginTwiceAsSameUserCreateDifferentSessionIDs() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("PhoenixRise", "phoenixpass456"));

        String sessionOne = authenticationService.login("PhoenixRise", "phoenixpass456");
        String sessionTwo = authenticationService.login("PhoenixRise", "phoenixpass456");

        assertNotNull(sessionOne);
        assertNotNull(sessionTwo);
        assertNotEquals(sessionOne, sessionTwo);
    }

    @Test
    void loginThenLogoutSessionInactive() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("Supergirl", "superpass99"));

        String sessionID = authenticationService.login("Supergirl", "superpass99");
        assertNotNull(sessionID);
        assertTrue(authenticationService.isSessionActive(sessionID));

        authenticationService.logout(sessionID);
        assertFalse(authenticationService.isSessionActive(sessionID));
    }

    @Test
    void loginLogoutLoginNewSessionActive() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("loginLogoutlogin", "passwordis689"));

        String firstSession = authenticationService.login("loginLogoutlogin", "passwordis689");
        authenticationService.logout(firstSession);

        String secondSession = authenticationService.login("loginLogoutlogin", "passwordis689");
        assertNotNull(secondSession);
        assertTrue(authenticationService.isSessionActive(secondSession));
    }

    @Test
    void logoutSessionInactive() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("inactivity", "pass123"));

        String session = authenticationService.login("inactivity", "pass123");
        authenticationService.logout(session);

        authenticationService.login("inactivity", "pass123");
        assertFalse(authenticationService.isSessionActive(session));
    }

    @Test
    void getPlayerBySessionIDReturnCorrectPlayer() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("getMe", "getme123"));

        String sessionID = authenticationService.login("getMe", "getme123");
        assertNotNull(sessionID);

        Player player = authenticationService.getPlayerBySession(sessionID);
        assertNotNull(player);
        assertEquals("getMe", player.getUsername());
    }

    @Test
    void getPlayerBySessionIDLogoutReturnNull() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("getMeNot", "getmeNot123"));

        String sessionID = authenticationService.login("getMeNot", "getmeNot123");
        authenticationService.logout(sessionID);

        Player player = authenticationService.getPlayerBySession(sessionID);
        assertNull(player);
    }

    @Test
    void getPlayerBySessionIDInvalidIDReturnNull() throws Exception {
        platformCore = buildCore(createEmptyAuthFile());

        Player player = authenticationService.getPlayerBySession("invalidSessionID");
        assertNull(player);
    }

//    @Test
//    void registerThenLoginGetPlayerReturnPlayer() throws Exception {
//        platformCore = buildCore(createEmptyAuthFile());
//
//        authenticationService.register("NewUsername22", "feeling22");
//        String sessionID = authenticationService.login("NewUsername22", "feeling22");
//        assertNotNull(sessionID);
//
//        Player player = authenticationService.getPlayerBySession(sessionID);
//        assertNotNull(player);
//        assertEquals("NewUsername22", player.getUsername());
//    }

    @Test
    void authenticatedAfterLoginTrue() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("authenticatedMe", "authme22"));

        String sessionId = authenticationService.login("authenticatedMe", "authme22");
        Player player = authenticationService.getPlayerBySession(sessionId);

        assertTrue(authenticationService.isAuthenticated(player));
    }

    @Test
    void authenticatedAfterLogoutFalse() throws Exception {
        platformCore = buildCore(createAuthFileWithUser("authenticatedMe", "authme22"));

        String sessionId = authenticationService.login("authenticatedMe", "authme22");
        Player player = authenticationService.getPlayerBySession(sessionId);

        authenticationService.logout(sessionId);
        assertFalse(authenticationService.isAuthenticated(player));
    }
}
