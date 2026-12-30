package ClientManagement;

import Core.SnakeGame;
import GameLogic.Snake;

public abstract class Client {
    protected int playerID;
    protected String username;
    protected SnakeGame game;
    protected Snake snake;
    protected boolean running;

    public void setSnakeDirection(char direction) { snake.changeDirection(direction); }
    public boolean isAlive() { return snake.isAlive(); }
    public int getID() { return playerID; }
    public String getUsername() { return username; }
    public Snake getSnake() { return snake; }

    public void goAgain() {
        snake = new Snake(this);
        game.addSnake(snake);
    }    
}
