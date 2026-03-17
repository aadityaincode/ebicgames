package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller for the turn notification popup
 * @author Gurjeet Grewal
 * @version 1.0
 */
public class TurnNotificationController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label sessionLabel;

    /**
     * Sets the session info displayed in the popup
     * @param sessionId the session the player should return to
     */
    public void setSessionId(String sessionId) {
        sessionLabel.setText("session: " + sessionId);
    }
}
