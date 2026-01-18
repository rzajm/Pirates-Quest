package ass3;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LevelManager {
    private List<Island> islands;

    public LevelManager() {
        islands = new ArrayList<>();
        islands.add(new Island(200, 200, true));
        islands.add(new Island(400, 300, false));
        islands.add(new Island(600, 400, true));
    }

    public void draw(Graphics g) {
        for (Island island : islands) {
            island.draw(g);
        }
    }

    public List<Island> getIslands() {
        return islands;
    }
}
