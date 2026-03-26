package ca.ucalgary.seng300.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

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

    @FXML
    private Button resumeButton;

    @FXML
    private Button dismissButton;

    private String sessionId;

    /**
     * Sets the session info displayed in the popup
     * @param sessionId the session the player should return to
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
        sessionLabel.setText("session: " + sessionId);
    }

    /**
     * Called when the player clicks resume game
     * TODO: notify LobbyUIController to navigate to the game session
     */
    @FXML
    private void onResumeGame() {
        closePopup();
    }

    /**
     * Called when player clicks Dismiss
     */
    @FXML
    private void onDismiss() {
        closePopup();
    }

    /**
     * Closes the popup window
     */
    private void closePopup() {
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }
}
