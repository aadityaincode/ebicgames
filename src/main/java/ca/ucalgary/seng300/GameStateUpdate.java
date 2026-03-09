package ca.ucalgary.seng300;
import java.util.List;

public class GameStateUpdate {
    private String sessionId;
    private List<String> recipients;
    private String status;
    private String activePlayerId;
    private Object payload;
    public GameStateUpdate() {
        //empty constructor
    }

    //getter and setter methods
    public String getSessionId(){ return sessionId; }
    public void setSessionId(String sessionId){ this.sessionId = sessionId; }

    public List<String> getRecipients(){ return recipients; }
    public void setRecipients(List<String> recipients){ this.recipients = recipients; }

    public String status(){ return status; }
    public void setStatus(String status){ this.status = status; }

    public String getActivePlayerId(){ return activePlayerId; }
    public void setActivePlayerId( String activePlayerId ){ this.activePlayerId = activePlayerId; }

    public Object getPayload(){ return payload; }
    public void setPayload( Object payload ){ this.payload = payload; }

}
