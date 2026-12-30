package GameLogic;
import java.util.ArrayList;

import ClientManagement.Client;


public class Snake {
    private static final int FRAME_SIZE = 800, UNIT_SIZE = FRAME_SIZE / 20;
    private ArrayList<SnakeParts> parts;
    private SnakeHead head;
    private char direction, lastDirection;
    private int applesEaten;
    private boolean alive;
    private Client owner;

    public Snake(Client client) {
        parts = new ArrayList<>();
        head = new SnakeHead(360, 360, this);
        parts.add(head);
        applesEaten = 0;
        direction = 'R';
        owner = client;
        alive = true;
    }

    public void move() {
        for (int i = parts.size() - 1; i > 0; i--) {
            SnakeParts current = parts.get(i);
            SnakeParts previous = parts.get(i - 1);
            current.setPosition(previous.getX(), previous.getY());
        }

        switch (direction) {
            case 'U': head.setY(head.getY() - UNIT_SIZE); break;
            case 'D': head.setY(head.getY() + UNIT_SIZE); break;
            case 'L': head.setX(head.getX() - UNIT_SIZE); break;
            case 'R': head.setX(head.getX() + UNIT_SIZE); break;
        }

        //head.setX((head.getX() + FRAME_SIZE) % FRAME_SIZE);
        //head.setY((head.getY() + FRAME_SIZE) % FRAME_SIZE);

    }

    public void killed() { alive = false; }
    public boolean isAlive() { return alive; }

    public char getDirection() { return direction; }
    public void changeDirection(char direction) { this.direction = direction; }
    public char getLastDirection() { return lastDirection; }
    public void setLastDirection(char direction) { this.lastDirection = direction; }

    public boolean checkApple(int x, int y) {
        if (head.checkCollision(x, y)) {
            parts.add(new SnakeBody(UNIT_SIZE));
            applesEaten += 1;
            return true;
        } else {
            return false;
        }
    }

    public boolean checkCollision() {
        if (head.getX() < 0 ||
            head.getX() >= FRAME_SIZE ||
            head.getY() < 0 ||
            head.getY() >= FRAME_SIZE) {
            return true;
        }

        for (int i = parts.size() - 1; i > 0; i--) {
            if (head.checkCollision(parts.get(i).getX(), parts.get(i).getY())) {
                return true;
            }
        }

        return false;
    }

    public boolean checkCollision(int x, int y) {
        return head.checkCollision(x, y);
    }

    public int getApplesEaten() { return applesEaten; }
    public ArrayList<SnakeParts> getSnakeParts() { return parts; }
    public Client getOwner() { return owner; }
    public int getX() { return head.getX(); }
    public int getY() { return head.getY(); }
    public SnakeHead getSnakeHead() { return head; }
    public int getSize() { return parts.size(); }
}
