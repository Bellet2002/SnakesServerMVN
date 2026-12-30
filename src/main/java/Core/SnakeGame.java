package Core;

import java.util.List;
import java.awt.Color;
import java.awt.Point;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import ClientManagement.AiClient;
import ClientManagement.Client;
import ClientManagement.RealClient;
//import Database.DatabaseUtility;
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
    //Använder testmode för att skifta mellan ai och real client
    private boolean testmode = true;
    private Apple apple;
    private List<Snake> snakes = new CopyOnWriteArrayList<Snake>();
    //private ArrayList<String> highscores;

    private List<AiClient> aiClients = new ArrayList<>();
    
    public SnakeGame() {
        apple = new Apple(FRAME_SIZE, UNIT_SIZE);
        running = true;
        //highscores = DatabaseUtility.getHighScores();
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

    //Lägger till en ai om testmode
    public synchronized void addPlayer(Client client) {
        if (testmode) {
            AiClient ai = new AiClient(this);
            aiClients.add(ai);
            players.add(ai);
            players.add(client);
            addSnake(ai.getSnake());
        } else {
            players.add(client);
            addSnake(client.getSnake());
        }

        sendGameState();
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

    //Gameloopen, uppdaterar antalets ticks varje gång den skickar game state samt kallar på learn för alla ais i slutet av loopen, då dom har ackulumerat sina rewards.
    public void gameLoop() {
        int tick = 0;
        while (running) {
            move();
            checkApple();
            checkCollision();
            if (tick % 2 == 0) {
                sendGameState();
                for (AiClient ai : aiClients) {
                    ai.updateTicks();
                    ai.reward(-0.01);
                }
            }
            for (AiClient ai : aiClients) {
                ai.learn();
            }
            try { Thread.sleep(100); } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    //Låter AI kalkylera sina egna moves och belönar dom baserat på dessa
    private void move() {
        for (Snake snake : snakes) {
            int oldDist = 0;
            if (snake.getOwner() instanceof AiClient ai) {
                ai.setLastDirection(snake.getDirection());
                oldDist = distance(snake, apple);
                char action = ai.chooseDirection();
                snake.changeDirection(action);
            }
            snake.setLastDirection(snake.getDirection());
            snake.move();
            if (snake.getOwner() instanceof AiClient ai) {
                int newDist = distance(snake, apple);

                double reward =
                    (oldDist - newDist) * 0.5   // reduced shaping
                    + dangerPenalty(snake);      // NEW safety signal

                ai.reward(reward);
            }
        }
    }

    //Belönar ai om dom tar ett äpple
    private void checkApple() {
        for (Snake snake : snakes) {
            if (snake.checkApple(apple.getX(), apple.getY())) {
                apple = new Apple(FRAME_SIZE, UNIT_SIZE);

                if (snake.getOwner() instanceof AiClient ai) {
                    ai.reward(1);
                }
            }
        }
    }

    //Bestraffar ai om dom kolliderar
    private void checkCollision() {
        for (Snake snake : snakes) {
            if (snake.checkCollision()) {
                snake.killed();
                removeSnake(snake);
                //DatabaseUtility.addScore(snake.getOwner().getUsername(), snake.getApplesEaten());
                //sendHighscores();

                if (snake.getOwner() instanceof AiClient ai) {
                    ai.reward(-5);
                    respawnAi(ai);
                }
            } else {
                for (Snake otherSnake : snakes) {
                    if (!snake.equals(otherSnake)) {
                        ArrayList<SnakeParts> snakeParts = otherSnake.getSnakeParts();
                        for (SnakeParts part : snakeParts) {
                            if (snake.checkCollision(part.getX(), part.getY())) {
                                snake.killed();
                                removeSnake(snake);
                                //DatabaseUtility.addScore(snake.getOwner().getUsername(), snake.getApplesEaten());
                                //sendHighscores();

                                if (snake.getOwner() instanceof AiClient ai) {
                                    ai.reward(-5);
                                    respawnAi(ai);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    //Respawnar ai när dom dör
    private void respawnAi(AiClient ai) {
        Snake newSnake = new Snake(ai);
        ai.setSnake(newSnake);
        addSnake(newSnake);
    }

    private synchronized void sendGameState() {
        GameState state = buildGameState();
        ServerOutput output = new ServerOutput(state);
        for (Client client : players) {
            if (client instanceof RealClient realClient) {
                try {
                    realClient.getObjectOutput().writeObject(output);
                    realClient.getObjectOutput().flush();
                } catch (IOException e) { removePlayer(client); removeSnake(client.getSnake()); }
            } else if (client instanceof AiClient aiClient) {
                aiClient.updateGameState(state);
            }
        }
    }

    /*private synchronized void sendHighscores() {
        highscores = DatabaseUtility.getHighScores();
        ServerOutput output = new ServerOutput(new HighscoreUpdate(highscores));
        for (Client client : players) {
            if (client instanceof RealClient realClient) {
                realClient.broadcastHighscores(output);
            }
        }
    }*/

    private synchronized GameState buildGameState() {
        List<List<SnakePartInfo>> snakesInfo = new ArrayList<>();
        for (Snake snake : snakes) {
            List<SnakePartInfo> partsInfo = new ArrayList<>();
            for (SnakeParts part : snake.getSnakeParts()) {
                boolean isHead = (part instanceof SnakeHead) ? true : false;
                int ownerID = (part instanceof SnakeHead head) ? head.getOwner().getOwner().getID() : -1;
                Color color = (part instanceof SnakeHead) ? Color.BLACK : ((SnakeBody)part).getColor();
                partsInfo.add(new SnakePartInfo(part.getX(), part.getY(), color, isHead, ownerID));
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

    //Kalkylerar distansen mellan snake och apple så man kan belöna agenten
    private int distance(Snake snake, Apple apple) {
        int snakeX = snake.getX() / UNIT_SIZE;
        int snakeY = snake.getY() / UNIT_SIZE;

        int appleX = apple.getX() / UNIT_SIZE;
        int appleY = apple.getY() / UNIT_SIZE;

        return Math.abs(snakeX - appleX)
            + Math.abs(snakeY - appleY);
    }

    //Kalkylerar distansen mellan snake och fara så den kan bestraffa agenten
    private double dangerPenalty(Snake snake) {
        int headX = snake.getX();
        int headY = snake.getY();

        for (SnakeParts p : snake.getSnakeParts()) {
            if (p == snake.getSnakeHead()) continue;

            if (p.getX() == headX && p.getY() == headY) {
                return -2;
            }
        }

        if (headX < UNIT_SIZE || headX >= FRAME_SIZE - UNIT_SIZE ||
            headY < UNIT_SIZE || headY >= FRAME_SIZE - UNIT_SIZE) {
            return -0.2;
        }

        return 0;
    }
}
