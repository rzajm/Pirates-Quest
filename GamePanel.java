package ass3;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.*;
import javax.imageio.ImageIO;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class GamePanel extends JPanel {
    private CellType[][] map;
    private int[][] enemyLevels;
    private boolean[][] defeatedEnemies;
    private boolean[][] lootedIslands;
    private Player player;
    private Image playerImage, enemyImage, islandImage, finishImage, greylandImage, ruinImage;
    private final int CELL_SIZE = 80;
    private Random random = new Random();
    private Timer gameTimer;
    private int elapsedSeconds = 0;
    private final int requiredLevel;

    // Method to end the game and ask for the player's name
    private void endGame() {
        String playerName = JOptionPane.showInputDialog(this, "Enter your name:");

        // If the player cancels or doesn't input anything, set default name
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "Player";
        }

        int timeElapsed = elapsedSeconds;
        int level = player.getLevel();  // Assuming player object stores level info
        
        // Insert the score into the database
        Database.insertScore(playerName, timeElapsed, level);
        
        // Display top scores
        Database.getTopScores();
    }

    public GamePanel(CellType[][] map, int[][] enemyLevels, int requiredLevel) {
        this.map = map;
        this.enemyLevels = enemyLevels;
        this.requiredLevel = requiredLevel; 
        this.lootedIslands = new boolean[10][10];
        this.defeatedEnemies = new boolean[10][10];
        this.player = new Player(9, 0, 2);

        JOptionPane.showMessageDialog(
            this,
            "⚓ The required level to complete this map is: " + requiredLevel,
            "Game Start",
            JOptionPane.INFORMATION_MESSAGE
        );

        try {       
            playerImage = ImageIO.read(new File("src/data/images/ship.png"));
            enemyImage = ImageIO.read(new File("src/data/images/enemy_ship.png"));
            islandImage = ImageIO.read(new File("src/data/images/island.png"));
            finishImage = ImageIO.read(new File("src/data/images/finish.png"));
            greylandImage = ImageIO.read(new File("src/data/images/greyland.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        startTimer();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W: movePlayer(-1, 0); break;
                    case KeyEvent.VK_A: movePlayer(0, -1); break;
                    case KeyEvent.VK_S: movePlayer(1, 0); break;
                    case KeyEvent.VK_D: movePlayer(0, 1); break;
                    case KeyEvent.VK_F: lootIsland(); break;
                }
            }
        });
        setFocusable(true);
    }


    private void startTimer() {
        gameTimer = new Timer();
        gameTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                elapsedSeconds++;
                repaint();
            }
        }, 1000, 1000);
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int remainingSeconds = seconds % 60;
        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

    private void stopTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }
    }
    private boolean isInBounds(int row, int col) {
    return row >= 0 && row < map.length && col >= 0 && col < map[0].length;
}

    private void movePlayer(int dRow, int dCol) {
        int newRow = player.getRow() + dRow;
        int newCol = player.getCol() + dCol;

        if (isValidMove(newRow, newCol)) {
            checkPlayerEncounter(newRow, newCol);
            map[player.getRow()][player.getCol()] = CellType.EMPTY;
            player.setRow(newRow);
            player.setCol(newCol);
            map[newRow][newCol] = CellType.PLAYER;
            repaint();
        }
    }

    private boolean isValidMove(int row, int col) {
        if (row < 0 || row >= 10 || col < 0 || col >= 10) {
            return false;
        }
        if (map[row][col] == CellType.ISLAND) {
            JOptionPane.showMessageDialog(this,
                "You cannot move onto an island!",
                "Invalid Move",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

 private void checkPlayerEncounter(int row, int col) {
    if (isInBounds(row, col)) {
        if (map[row][col] == CellType.ENEMY_SHIP && !defeatedEnemies[row][col]) {
            handleShipBattle(row, col);
            return;
        }

        if (map[row][col] == CellType.FINISH) {
            stopTimer();

            // Check if the player has met the required level
            if (player.getLevel() >= requiredLevel) {
                // Prompt for the player's name
                String playerName = JOptionPane.showInputDialog(this, "Enter your name:");

                // Ensure that the player provides a valid name
                if (playerName == null || playerName.trim().isEmpty()) {
                    playerName = "Unknown Player"; // Default name if the player doesn't provide one
                }

                int timeElapsed = elapsedSeconds; // The time it took the player to finish the game
                int playerLevel = player.getLevel(); // The player's level when they reach the finish

                // Insert the winner's score into the database
                Database.insertScore(playerName, timeElapsed, playerLevel);

                // Display victory message
                JOptionPane.showMessageDialog(this,
                        "🎉 Congratulations! You won the game!\n⏱️ Time Taken: " + formatTime(elapsedSeconds) +
                                "\n🏆 Final Level: " + player.getLevel(),
                        "Victory!",
                        JOptionPane.INFORMATION_MESSAGE);

                // Display the top 10 scores after the game finishes
                Database.getTopScores(); // Display the top 10 scores from the database
            } else {
                JOptionPane.showMessageDialog(this,
                        "😞 Unfortunately, your level is not enough to win.\n⏱️ Time Taken: " + formatTime(elapsedSeconds) +
                                "\n⚓ Required Level: " + requiredLevel +
                                "\n⚓ Your Level: " + player.getLevel(),
                        "Game Over",
                        JOptionPane.ERROR_MESSAGE);
            }

            // Exit the game
            System.exit(0);
        }
    }
}


private void handleShipBattle(int row, int col) {
    int enemyLevel = enemyLevels[row][col];

    if (player.getLevel() > enemyLevel) {
        winBattle(row, col, enemyLevel);
    } else if (player.getLevel() < enemyLevel) {
        loseBattle(enemyLevel);
    } else { 
        if (random.nextBoolean()) {
            winBattle(row, col, enemyLevel);
        } else {
            loseBattle(enemyLevel);
        }
    }
}

   private void winBattle(int row, int col, int enemyLevel) {
    player.levelUp(enemyLevel); 
    defeatedEnemies[row][col] = true;
    enemyLevels[row][col] = 0; 
    map[row][col] = CellType.EMPTY; 

    JOptionPane.showMessageDialog(this,
        "You won the battle!\nEnemy Level: " + enemyLevel + "\nYour New Level: " + player.getLevel(),
        "Victory!",
        JOptionPane.INFORMATION_MESSAGE);

    repaint();
}


private void loseBattle(int enemyLevel) {
    stopTimer();
    JOptionPane.showMessageDialog(this,
        "You lost the battle!\nEnemy Level: " + enemyLevel + "\nYour Level: " + player.getLevel() +
        "\nTime Taken: " + formatTime(elapsedSeconds),
        "Game Over",
        JOptionPane.ERROR_MESSAGE);
    System.exit(0);
}


    private void lootIsland() {
        int row = player.getRow();
        int col = player.getCol();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int newRow = row + i;
                int newCol = col + j;
                if (isInBounds(newRow, newCol) && map[newRow][newCol] == CellType.ISLAND) {
                    if (lootedIslands[newRow][newCol]) {
                        JOptionPane.showMessageDialog(this,
                            "This island has already been looted!",
                            "Already Looted",
                            JOptionPane.WARNING_MESSAGE);
                    } else {
                        player.levelUp(2);
                        lootedIslands[newRow][newCol] = true;
                        repaint();
                        JOptionPane.showMessageDialog(this,
                            "You looted the island! +2 Level",
                            "Loot Successful",
                            JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                }
            }
        }
    }
@Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    for (int row = 0; row < 10; row++) {
        for (int col = 0; col < 10; col++) {
            g.setColor(Color.BLUE);
            g.fillRect(col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE);

            if (map[row][col] == CellType.FINISH) {
                g.drawImage(finishImage, col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
            } else if (map[row][col] == CellType.ENEMY_SHIP) {
                g.drawImage(defeatedEnemies[row][col] ? ruinImage : enemyImage, col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
                if (!defeatedEnemies[row][col]) {
                    g.setColor(Color.WHITE);
                    g.drawString("Lv: " + enemyLevels[row][col], col * CELL_SIZE + 10, row * CELL_SIZE - 5);
                }
            } else if (map[row][col] == CellType.ISLAND) {
                g.drawImage(lootedIslands[row][col] ? greylandImage : islandImage, col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
            } else if (map[row][col] == CellType.PLAYER) {
                g.drawImage(playerImage, col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
                g.setColor(Color.WHITE);
                g.drawString("Lv: " + player.getLevel(), col * CELL_SIZE + 10, row * CELL_SIZE - 5);
            }
        }
    }

    g.setColor(Color.WHITE);
    g.setFont(new Font("Arial", Font.BOLD, 16));
    g.drawString("Time: " + formatTime(elapsedSeconds), 10, 20);
}

}