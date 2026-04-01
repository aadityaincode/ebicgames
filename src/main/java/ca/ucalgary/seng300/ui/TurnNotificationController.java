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

    private LobbyUIController lobbyController;

    /**
     * Sets the session info displayed in the popup
     * @param sessionId the session the player should return to
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
        sessionLabel.setText("Session: " + sessionId);
    }

    /**
     * Stores the lobby controller that opened this popup.
     *
     * @param lobbyController the active lobby controller
     */
    public void setLobbyController(LobbyUIController lobbyController) {
        this.lobbyController = lobbyController;
    }

    /**
     * Called when the player clicks resume game
     * TODO: notify LobbyUIController to navigate to the game session
     */
    @FXML
    private void onResumeGame() {
        System.out.println("Resume Game clicked for session: " + sessionId);
        closePopup();
    }

    /**
     * Called when player clicks Dismiss
     */
    @FXML
    private void onDismiss() {
        System.out.println("Dismiss clicked for session: " + sessionId);
        closePopup();
    }

    /**
     * Closes the popup window
     */
    private void closePopup() {
        if (titleLabel != null && titleLabel.getScene() != null) {
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            if (stage != null){
                stage.close();
            }
        } else {
            System.err.println("Could not close popup: stage was null.");
        }
    }
}
