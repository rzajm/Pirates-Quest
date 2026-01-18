package ass3;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class MapLoader {
    public static CellType[][] loadMap(String filename, int[][] enemyLevels) {
        CellType[][] map = new CellType[10][10];

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            int row = 0;

            while ((line = br.readLine()) != null && row < 10) {
                String[] cells = line.split(" ");
                for (int col = 0; col < 10; col++) {
                    String cell = cells[col];
                    map[row][col] = CellType.fromString(cell);

                    if (cell.startsWith("E")) {
                        enemyLevels[row][col] = Integer.parseInt(cell.substring(1));
                    } else {
                        enemyLevels[row][col] = 0;
                    }
                }
                row++;
            }
        } catch (IOException e) {
            System.out.println("Error loading map: " + e.getMessage());
        }

        return map;
    }

    public static int loadRequiredLevel(String filename) {
        int requiredLevel = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            String lastLine = null;
            while ((line = br.readLine()) != null) {
                lastLine = line;
            }
            if (lastLine != null && lastLine.matches("\\d+")) {
                requiredLevel = Integer.parseInt(lastLine.trim());
            }
        } catch (IOException e) {
            System.out.println("Error reading required level: " + e.getMessage());
        }
        return requiredLevel;
    }
}
