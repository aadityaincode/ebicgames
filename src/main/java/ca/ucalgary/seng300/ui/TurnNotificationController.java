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

    @FXML
    private Label messageLabel;

    private String sessionId;

    private LobbyUIController lobbyController;

    /**
     * Sets the session info displayed in the popup
     * @param sessionId the session the player should return to
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
        sessionLabel.setText("session: " + sessionId);
    }

    // sets lobby controller that opened this popup, allows the popup to call back into lobby when resume is clicked
    public void setLobbyController(LobbyUIController lobbyController) {
        this.lobbyController = lobbyController;
    }

    /**
     * Called when the player clicks resume game
     * TODO: notify LobbyUIController to navigate to the game session
     */
    @FXML
    private void onResumeGame() {
        if (lobbyController != null && sessionId != null && !sessionId.isBlank()) {
            lobbyController.resumeGameSession(sessionId);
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
     * Closes the popup window
     */
    private void closePopup() {
        if (messageLabel != null && messageLabel.getScene() != null){
            Stage stage = (Stage) messageLabel.getScene().getWindow();
            if (stage != null){
                stage.close();
            }
        }
    }
}
