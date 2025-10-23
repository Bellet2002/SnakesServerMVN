package GameLogic;
import java.awt.Color;

public class SnakeBody implements SnakeParts {
    private static final Color[] COLORS = new Color[] {
        Color.GREEN, Color.BLUE, Color.RED, Color.YELLOW
    };
    private static int colorCounter;
    private int posX, posY;
    private Color color;

    public SnakeBody(int unitSize) {
        this.posX = -unitSize;
        this.posY = -unitSize;

        if (colorCounter <= 3) {
            color = COLORS[colorCounter];
            colorCounter++;
        } else {
            colorCounter = 0;
            color = COLORS[colorCounter];
            colorCounter++;
        }
    }

    public void setPosition(int x, int y) {
        posX = x;
        posY = y;
    }

    @Override
    public int getX() { return posX; }
    public int getY() { return posY; }
    public Color getColor() { return color; }
}
