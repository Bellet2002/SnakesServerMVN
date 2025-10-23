package Serials;

import java.awt.event.ActionEvent;
import java.io.Serializable;

public class ClientOutput implements Serializable {
    public enum Type { PLAYER_INPUT, CHAT_MESSAGE, KEY, RESTART }
    private Type type;
    private Object output;

    public ClientOutput(Object output) {
        if (output instanceof PlayerInput) {
            type = Type.PLAYER_INPUT;
        } else if (output instanceof ActionEvent) {
            type = Type.RESTART;
        } else {
            type = (output instanceof ChatMessage) ? Type.CHAT_MESSAGE : Type.KEY;
        }
        this.output = output;
    }

    public Type getType() { return type; }
    public Object getOutput() { return output; }
}