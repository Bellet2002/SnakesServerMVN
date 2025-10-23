package GameLogic;
import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;

public class Apple {
    private static Random rand = new Random();
    private int posX, posY, unitSize;

    public Apple(int frameSize, int unitSize) {
        this.unitSize = unitSize;
        posX = rand.nextInt((int)frameSize / unitSize) * unitSize;
        posY = rand.nextInt((int)frameSize / unitSize) * unitSize;
    }

    public void draw(Graphics g) {
        g.setColor(Color.red);
        g.fillOval(posX, posY, unitSize, unitSize);
    }

    public int getX() {
        return posX;
    }

    public int getY() {
        return posY;
    }
}
