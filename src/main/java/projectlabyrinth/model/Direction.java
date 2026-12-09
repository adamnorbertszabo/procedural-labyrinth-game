package projectlabyrinth.model;

public enum Direction 
{
    EAST(2, 1, 0),
    SOUTH(4, 0, 1),
    WEST(8, -1, 0),
    NORTH(1, 0, -1);

    public int getWallBit() {
        return wallBit;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }
    
    private final int wallBit;
    private final int dx;
    private final int dy;
    
    Direction(int wallBit, int dx, int dy)
    {
        this.wallBit = wallBit;
        this.dx = dx;
        this.dy = dy;
    }
    
    public Direction opposite()
    {
        return switch(this)
        {
            case EAST -> WEST;
            case WEST -> EAST;
            case SOUTH -> NORTH;
            case NORTH -> SOUTH;
        };
    }
}
