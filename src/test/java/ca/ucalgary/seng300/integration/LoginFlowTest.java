package ca.ucalgary.seng300.integration;

import ca.ucalgary.seng300.core.PlatformCore;
import ca.ucalgary.seng300.ui.LoginController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class LoginFlowTest {

    private LoginController controller;
    private PlatformCore testCore;
    private boolean navigatedToLobby;
    private boolean navigatedToSignup;

}
