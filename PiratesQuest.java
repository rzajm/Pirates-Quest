package ass3;

public class PiratesQuest {
    public static void main(String[] args) {
        Database.createTable();
        System.out.println("Starting Pirate's Quest...");

        int[][] enemyLevels = new int[10][10];
        int requiredLevel;

        CellType[][] map = MapLoader.loadMap("src/data/input.txt", enemyLevels);
        requiredLevel = MapLoader.loadRequiredLevel("src/data/input.txt");
        
        System.out.println("Required Level to Finish: " + requiredLevel);

        GameWindow window = new GameWindow(map, enemyLevels, requiredLevel);
        window.setVisible(true);
        Database.getTopScores();

    }
}
