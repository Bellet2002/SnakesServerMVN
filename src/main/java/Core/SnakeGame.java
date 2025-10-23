package Core;

import java.util.List;
import java.awt.Color;
import java.awt.Point;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import ClientManagement.Client;
import Database.DatabaseUtility;
import GameLogic.Apple;
import GameLogic.Snake;
import GameLogic.SnakeBody;
import GameLogic.SnakeHead;
import GameLogic.SnakeParts;
import Serials.GameState;
import Serials.HighscoreUpdate;
import Serials.PlayerInput;
import Serials.ServerOutput;
import Serials.SnakePartInfo;


public class SnakeGame {
    private static final int FRAME_SIZE = 800;
    private static final int UNIT_SIZE = FRAME_SIZE / 20;
    private static List<Client> players = new CopyOnWriteArrayList<Client>();

    private boolean running;
    private Apple apple;
    private List<Snake> snakes = new CopyOnWriteArrayList<Snake>();
    private ArrayList<String> highscores;
    
    public SnakeGame() {
        apple = new Apple(FRAME_SIZE, UNIT_SIZE);
        running = true;
        highscores = DatabaseUtility.getHighScores();
    }

    public synchronized void handlePlayerInput(Client client, PlayerInput playerInput) {
        Snake snake = client.getSnake();
        char direction = playerInput.getDirection();

        if (!isOpposite(direction, snake.getLastDirection())) {
            snake.changeDirection(direction);
        }
    }

    private boolean isOpposite(char newDir, char lastDir) {
        return (newDir == 'L' && lastDir == 'R') ||
           (newDir == 'R' && lastDir == 'L') ||
           (newDir == 'U' && lastDir == 'D') ||
           (newDir == 'D' && lastDir == 'U');
    }

    public synchronized void addPlayer(Client client) {
        players.add(client);
        addSnake(client.getSnake());
    }

    public synchronized void addSnake(Snake snake) {
        snakes.add(snake);
    }

    public synchronized void removePlayer(Client client) {
        players.remove(client);
    }

    public synchronized void removeSnake(Snake snake) {
        snakes.remove(snake);
    }

    public List<Client> getClients() {
        return players;
    }

    public void gameLoop() {
        int tick = 0;
        while (running) {
            move();
            checkApple();
            checkCollision();
            if (tick % 2 == 0) {
                sendGameState();
            }
            try { Thread.sleep(100); } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    private void move() {
        for (Snake snake : snakes) {
            snake.move();
            snake.setLastDirection(snake.getDirection());
        }
    }

    private void checkApple() {
        for (Snake snake : snakes) {
            if (snake.checkApple(apple.getX(), apple.getY())) {
                apple = new Apple(FRAME_SIZE, UNIT_SIZE);
            }
        }
    }

    private void checkCollision() {
        for (Snake snake : snakes) {
            if (snake.checkCollision()) {
                snake.killed();
                removeSnake(snake);
                DatabaseUtility.addScore(snake.getOwner().getUsername(), snake.getApplesEaten());
                sendHighscores();
            } else {
                for (Snake otherSnake : snakes) {
                    if (!snake.equals(otherSnake)) {
                        ArrayList<SnakeParts> snakeParts = otherSnake.getSnakeParts();
                        for (SnakeParts part : snakeParts) {
                            if (snake.checkCollision(part.getX(), part.getY())) {
                                snake.killed();
                                removeSnake(snake);
                                DatabaseUtility.addScore(snake.getOwner().getUsername(), snake.getApplesEaten());
                                sendHighscores();
                            }
                        }
                    }
                }
            }
        }
    }

    private synchronized void sendGameState() {
        GameState state = buildGameState();
        ServerOutput output = new ServerOutput(state);
        for (Client client : players) {
            try {
                client.getObjectOutput().writeObject(output);
                client.getObjectOutput().flush();
            } catch (IOException e) { removePlayer(client); removeSnake(client.getSnake()); }
        }
    }

    private synchronized void sendHighscores() {
        highscores = DatabaseUtility.getHighScores();
        ServerOutput output = new ServerOutput(new HighscoreUpdate(highscores));
        for (Client client : players) {
            client.broadcastHighscores(output);
        }
    }

    private synchronized GameState buildGameState() {
        List<List<SnakePartInfo>> snakesInfo = new ArrayList<>();
        for (Snake snake : snakes) {
            List<SnakePartInfo> partsInfo = new ArrayList<>();
            for (SnakeParts part : snake.getSnakeParts()) {
                boolean isHead = (part instanceof SnakeHead) ? true : false;
                Color color = (part instanceof SnakeHead) ? Color.BLACK : ((SnakeBody)part).getColor();
                partsInfo.add(new SnakePartInfo(part.getX(), part.getY(), color, isHead));
                isHead = false;
            }
            snakesInfo.add(partsInfo);
        }

        Map<Integer, Boolean> aliveStatus = new HashMap<>();
        Map<Integer, Integer> scoreboard = new HashMap<>();
        for (Client client : players) {
            aliveStatus.put(client.getID(), client.isAlive());
            scoreboard.put(client.getID(), client.getSnake().getApplesEaten());
        }
        return new GameState(snakesInfo, new Point(apple.getX(), apple.getY()), aliveStatus, scoreboard);
    }
}
