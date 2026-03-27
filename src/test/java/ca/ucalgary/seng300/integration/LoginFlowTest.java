package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.NotificationService;
import ca.ucalgary.seng300.service.RegistrationStatus;
import ca.ucalgary.seng300.ui.LoginController;
import com.sun.source.tree.AssertTree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoginFlowTest {

    private AuthenticationService authenticationService;
    private PlatformCore platformCore;

    private static final String authDatabaseJson = "src/test/resources/TestAuthDatabase.json";
    private static final String playerDatabaseJson = "src/test/resources/TestPlayerDatabase.json";
    private boolean navigatedToLobby;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationService();
        authenticationService.setAuthDatabaseFilePath(authDatabaseJson);

        platformCore = new PlatformCore(
                authenticationService,
                new GameSessionManager(),
                new NotificationService(),
                new PlatformSessionManager()
        );
    }

    @Test
    void signUpThenLoginInSuccess() {
        RegistrationStatus status = platformCore.register("kait", "pass12");
        assertEquals(RegistrationStatus.SUCCESS, status);
        assertTrue(platformCore.authenticate("kait", "pass12"));
    }

    @Test
    void duplicateUserReturnAlreadyExists() {
        platformCore.register("alex", "pass90k");
        RegistrationStatus duplicate = platformCore.register("alex", "pass90k");
        assertEquals(RegistrationStatus.USERNAME_EXISTS, duplicate);
    }

    @Test
    void usernameInvalidReturnTooShort() {
        RegistrationStatus status = platformCore.register("a","pass123");
        assertEquals(RegistrationStatus.USERNAME_TOO_SHORT, status);
    }

    @Test
    void passwordInvalidReturnTooShort() {
        RegistrationStatus status = platformCore.register("testing", "a");
        assertEquals(RegistrationStatus.PASSWORD_TOO_SHORT, status);
    }

    @Test
    void passwordInvalidReturnMissingNumber() {
        RegistrationStatus status = platformCore.register("EchoMaster", "superlongpassword");
        assertEquals(RegistrationStatus.PASSWORD_MISSING_NUMBER, status);
    }

    @Test
    void passwordInvalidReturnMissingLetter() {
        RegistrationStatus status = platformCore.register("Sonia", "12345678");
        assertEquals(RegistrationStatus.PASSWORD_MISSING_LETTER, status);
    }

    @Test
    void usernameInvalidReturnStartsWithNumber() {
        RegistrationStatus status = platformCore.register("1Caleb", "pass456");
        assertEquals(RegistrationStatus.USERNAME_STARTS_WITH_NUMBER, status);
    }

    @Test
    void usernameInvalidReturnInvalidSymbol() {
        RegistrationStatus status = platformCore.register("#1Player", "seng300");
        assertEquals(RegistrationStatus.USERNAME_INVALID_SYMBOL, status);
    }

    @Test
    void loginFailNavigationToLobbyFails() {
        navigatedToLobby = false;

        boolean result = platformCore.authenticate("notReal", "incorrectPass2");
        if (result) {
            navigatedToLobby = true;
        }

        assertFalse(navigatedToLobby);
    }

    @Test
    void loginSuccessNavigateToLobbyTrue() {
        navigatedToLobby = false;

        boolean result = platformCore.authenticate("PhoenixRise", "phoenixpass456");
        if (result) {
            navigatedToLobby = true;
        }

        assertTrue(navigatedToLobby);
    }
}
