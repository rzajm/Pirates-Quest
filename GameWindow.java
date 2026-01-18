package ass3;

import javax.swing.*;

public class GameWindow extends JFrame {
    public GameWindow(CellType[][] map, int[][] enemyLevels, int requiredLevel) {
        this.setTitle("Pirate's Quest");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1000, 800);
        this.add(new GamePanel(map, enemyLevels, requiredLevel));
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }
}
