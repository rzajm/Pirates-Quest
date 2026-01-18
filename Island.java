package ass3;

import java.awt.*;

public class Island {
    private int x, y;
    private boolean givesTreasure;

    public Island(int x, int y, boolean givesTreasure) {
        this.x = x;
        this.y = y;
        this.givesTreasure = givesTreasure;
    }

    public void draw(Graphics g) {
        g.setColor(givesTreasure ? Color.YELLOW : Color.GREEN);
        g.fillRect(x, y, 40, 40);
    }

    public boolean isTreasureIsland() {
        return givesTreasure;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
