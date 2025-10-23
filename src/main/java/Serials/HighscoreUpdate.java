package Serials;

import java.io.Serializable;
import java.util.ArrayList;

public class HighscoreUpdate implements Serializable {
    private final ArrayList<String> HIGHSCORES;

    public HighscoreUpdate(ArrayList<String> highscores) {
        HIGHSCORES = highscores;
    }

    public ArrayList<String> getHighscores() { return HIGHSCORES; }
}
