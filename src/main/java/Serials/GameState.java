package Serials;

import java.awt.Point;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class GameState implements Serializable {
    private List<List<SnakePartInfo>> snakes;
    private Point apple;
    private Map<Integer, Boolean> isAlive;
    private Map<Integer, Integer> scoreboard;

    public GameState(List<List<SnakePartInfo>> snakes, Point apple, Map<Integer, Boolean> isAlive, Map<Integer, Integer> scoreboard) {
        this.snakes = snakes;
        this.apple = apple;
        this.isAlive = isAlive;
        this.scoreboard = scoreboard;
    }

    public List<List<SnakePartInfo>> getSnakes() { return snakes; }
    public Point getApple() { return apple; }
    public Map<Integer, Boolean> isGameOver() { return isAlive; }
    public Map<Integer, Integer> getScoreboard() { return scoreboard; }
}

