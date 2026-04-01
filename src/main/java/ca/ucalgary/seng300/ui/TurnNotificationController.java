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
        if (sessionLabel != null){
            sessionLabel.setText("Session: " + sessionId);
        }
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
     * Resumes game from saved session (right now for p1 and p2 on same machine)
     */
    @FXML
    private void onResumeGame() {
        if(lobbyController != null && sessionId != null && !sessionId.isBlank()){
            closePopup();
            lobbyController.openSessionFromLobby(sessionId);
            return;
        }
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
     * Closes the popup window and notifies the lobby that popup is no longer open
     */
    private void closePopup() {
        if (lobbyController != null) {
            lobbyController.onTurnPopupClosed();
        }
        Stage stage = (Stage) dismissButton.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }
}
