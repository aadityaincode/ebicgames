package ca.ucalgary.seng300.domain;

public class GameStateUpdate {
    public Object eventObject;
    public String eventSessionId;
    public String eventPlayerId;
    public String eventMessage;

    // Event to be carried across platform/client
    public GameStateUpdate(Object eventObject, String eventSessionId, String eventPlayerId, String eventMessage) {
        this.eventObject = eventObject;
        this.eventSessionId = eventSessionId;
        this.eventPlayerId = eventPlayerId;
        this.eventMessage = eventMessage;
    }
}
