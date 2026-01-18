package ass3;

public enum CellType {
    EMPTY,
    PLAYER,
    ENEMY_SHIP,
    ISLAND,
    FINISH;

    public static CellType fromString(String cell) {
        if (cell.startsWith("E")) {
            try {
                int level = Integer.parseInt(cell.substring(1));
                if (level >= 1 && level <= 15) {
                    return ENEMY_SHIP;
                }
            } catch (NumberFormatException e) {
                return EMPTY; 
            }
        }

        switch (cell) {
            case "I":
                return ISLAND;
            case "F":
                return FINISH;
            case "P":
                return PLAYER;
            default:
                return EMPTY;
        }
    }
}
