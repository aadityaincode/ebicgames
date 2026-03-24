package ca.ucalgary.seng300.service;

import ca.ucalgary.seng300.core.PlatformSessionManager;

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

    /**
     * Creates a turn alert for the given player and routes it to the Lobby
     * Called by PlatformCore after the EventBus delivers a GameStateUpdate
     * With activePlayerID set to playerId
     * @param playerId the player whose turn it now is
     * @param sessionId the session they should return to
     */
    public void createTurnAlert(String playerId, String sessionId){
        // check if player is viewing lobby (implement):
        // if yes: -> showTurnPopup("It's your turn!", sessionId)
        // if no: -> queueTurnAlert(sessionId) and incrementTurnCounter()
    }

    /**
     * Wires the PlatformSessionManager so player session status can
     * be checked when routing alerts
     * @param sessionManager the active platform session manager
     */
    public void setSessionManager(PlatformSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }
}
