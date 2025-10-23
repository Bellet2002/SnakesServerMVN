package Serials;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    private String message;
    private String playerID;

    public ChatMessage(String message, String playerID) {
        this.message = message;
        this.playerID = playerID;
    }

    public String getMessage() { return message; }
    public String getPlayer() { return playerID; }
}
