package Serials;

import java.io.Serializable;

public class ServerOutput implements Serializable {
    public enum Type { OUTGOING_MESSAGE, OUTGOING_GAMESTATE, KEY, HIGHSCORES };
    private Type type;
    private Object output;

    public ServerOutput(Object object) {
        if (object instanceof GameState) {
            type = Type.OUTGOING_GAMESTATE;
        } else if (object instanceof ChatMessage) {
            type = Type.OUTGOING_MESSAGE;
        } else {
            type = (object instanceof HighscoreUpdate) ? Type.HIGHSCORES : Type.KEY;
        }
        output = object;
    }

    public Type getType() { return type; }
    public Object getOutput() { return output; }
}
