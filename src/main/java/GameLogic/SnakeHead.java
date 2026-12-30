package GameLogic;
import java.awt.Color;

public class SnakeHead implements SnakeParts {
    private int posX, posY;
    private Color color;
    private Snake owner;

    public SnakeHead(int x, int y, Snake owner) {
        posX = x;
        posY = y;
        color = Color.BLACK;
        this.owner = owner;
    }

    public boolean checkCollision(int x, int y) {
        if (x == posX && y == posY) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void setPosition(int x, int y) {
        posX = x;
        posY = y;
    }

    @Override
    public int getX() { return posX; }
    public int getY() { return posY; }
    public void setX(int x) { posX = x; }
    public void setY(int y) { posY = y; }
    public Color getColor() { return color; }

    public Snake getOwner() { return owner; }
}
