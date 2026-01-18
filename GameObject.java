package ass3;

import java.awt.*;

public abstract class GameObject {
    protected int x, y;

    public GameObject(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, 40, 40);
    }

    public abstract void draw(Graphics g);
}
