package ca.ucalgary.seng300.service;

import ca.ucalgary.seng300.core.PlatformSessionManager;
import ca.ucalgary.seng300.ui.LobbyUIController;

/**
 * Handles delivery of turn alerts to the appropriate player
 * Notifies the Lobby with a popup if the player is currently
 * viewing it, or queues the alert as a badge notification if they are not
 * @author Gurjeet Grewal (gurjeet.grewal1@ucalgary.ca)
 * @version 1.0
 */

public class NotificationService {

    // Used to check if player currently has an active session
    private PlatformSessionManager sessionManager;
    private LobbyUIController lobbyController;

    /**
     * Creates a turn alert for the given player and routes it to the Lobby
     * With activePlayerID set to playerId
     * @param playerId the player whose turn it now is
     * @param sessionId the session they should return to
     */
    public void createTurnAlert(String playerId, String sessionId){
        // Do not show popup if required pieces are missing
        if (lobbyController == null || sessionId == null || sessionId.isBlank()){
            return;
        }
        // Only show the popup if this lobby belongs to the player whose turn it is
        if (lobbyController.isCurrentPlayer(playerId)){
            lobbyController.showTurnPopup(sessionId);
        }
    }

    /**
     * Wires the PlatformSessionManager so player session status can
     * be checked when routing alerts
     * @param sessionManager the active platform session manager
     */
    public void setSessionManager(PlatformSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    /**
     * Register lobby controller so alerts can be displayed in the lobby UI when notification triggered
     * @param lobbyController Lobby controller that will handle popups
     */
    public void setLobbyController(LobbyUIController lobbyController) {
        this.lobbyController = lobbyController;
    }
}
