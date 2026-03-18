package ca.ucalgary.seng300;

public abstract class Networking {

    public abstract void handleConnections();

    public abstract void syncPlayers();

    public abstract void sendPlayerActions();

    public abstract void disconnectPlayer();

    public abstract void reconnectToGame();

}
