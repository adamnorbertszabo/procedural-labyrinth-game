package projectlabyrinth.model;

public enum Difficulty {
    EASY(15, 15, 2, 0, 1, 5, 0.75),
    MEDIUM(20, 20, 4, 2, 2, 3, 1.10),
    HARD(30, 30, 4, 3, 3, 2, 1.50 ),
    IMPOSSIBLE(50, 50, 5, 6, 5, 0, 1.85);

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getMaxDeadEndLength() {
        return maxDeadEndLength;
    }

    public int getKeys() {
        return keys;
    }

    public int getEnemies() {
        return enemies;
    }

    public int getMaxEvadeCharges() {
        return maxEvadeCharges;
    }

    public double getEvadeCursorSpeed() {
        return evadeCursorSpeed;
    }
    
    
    private final int width;
    private final int height;
    private final int maxDeadEndLength;
    private final int keys;
    private final int enemies;
    private final int maxEvadeCharges;
    private final double evadeCursorSpeed;
            
    private Difficulty(int width, int height, int maxDeadEndLength, int keys, int enemies, int maxEvadeCharges, double evadeCursorSpeed)
    {
        this.width = width;
        this.height = height;
        this.maxDeadEndLength = maxDeadEndLength;
        this.keys = keys;
        this.enemies = enemies;
        this.maxEvadeCharges = maxEvadeCharges;
        this.evadeCursorSpeed = evadeCursorSpeed;
    }
}
