package Serials;

import java.awt.Color;
import java.io.Serializable;

public class SnakePartInfo implements Serializable {
        private int x, y;
        private int colorRGB;
        private boolean isHead;
        private int ownerID;

        public SnakePartInfo(int x, int y, Color color, boolean isHead, int ownerID) {
            this.x = x;
            this.y = y;
            this.colorRGB = color.getRGB();
            this.isHead = isHead;
            this.ownerID = ownerID;
        }

        public int getX() { return x; }
        public int getY() { return y; }
        public Color getColor() { return new Color(colorRGB); }
        public boolean isHead() { return isHead; }
        public int getOwnerID() { return ownerID; }
    }
