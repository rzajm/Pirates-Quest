package ass3;

public class EnemyShip {
    private int x, y, level;

    public EnemyShip(int x, int y, int level) {
        this.x = x;
        this.y = y;
        this.level = level;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getLevel() {
        return level;
    }

    public boolean battle(Player player) {
        if (player.getLevel() > this.level) {
            player.levelUp(this.level);
            return true;
        } else {
            return false;
        }
    }
}
