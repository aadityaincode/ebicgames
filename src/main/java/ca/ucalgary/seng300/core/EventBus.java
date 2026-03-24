package ca.ucalgary.seng300.core;

import ca.ucalgary.seng300.domain.GameStateUpdate;

/**
 * Primary service for handling events related to GameSessionManager
 * @author Caleb Gacek (caleb.gacek@ucalgary.ca)
 * @version 1.0
 */

public class EventBus {
    /**
     * Sends an event to be processed by the platform core
     * @param event an instance of GameStateUpdate being used to update the platform core
     */
    public void publish(GameStateUpdate event) {

    }

    /**
     * Subscriber method for subscribing to a specified handler
     * @param handler the handler to subscribe to (subject to change)
     */
    public void subscribe(String handler) {

    }
}
