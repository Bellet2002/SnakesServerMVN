package Serials;

import java.io.Serializable;

public class PlayerInput implements Serializable {
    private char direction;

    public PlayerInput(char direction) {
        this.direction = direction;
    }

    public char getDirection() { return direction; }
}
