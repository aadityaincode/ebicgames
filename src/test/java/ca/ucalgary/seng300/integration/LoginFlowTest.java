package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.core.GameSessionManager;
import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.service.AuthenticationService;
import ca.ucalgary.seng300.service.NotificationService;
import ca.ucalgary.seng300.ui.LoginController;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class LoginFlowTest {

    private AuthenticationService authenticationService;
    private PlatformCore platformCore;

    private static final String authDatabaseJson = "src/test/resources/TestAuthDatabase.json";
    private static final String playerDatabaseJson = "src/test/resources/TestPlayerDatabase.json";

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
}
