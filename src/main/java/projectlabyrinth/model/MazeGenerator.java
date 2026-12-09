
package projectlabyrinth.model;
import java.util.Random;
import java.util.Stack;
import java.util.ArrayList;
import java.util.Collections;

public class MazeGenerator {
    private final Random rand = new Random();
    private int width;
    private int height;
    private int[][] mazeArr;
    
    public int[][] getMazeArr() {
        return this.mazeArr;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
    
    public MazeGenerator(Difficulty difficulty, Maze maze)
    {
        this.width = difficulty.getWidth();
        this.height = difficulty.getHeight();
        //feltöltjük az alap pályát 15-ös értékekkel, ez lesz a W, E, S, N értékek összege, amikor minden irányban van fal
        mazeArr = new int[width][height];
        for(int i = 0; i < width; ++i)
        {
            for(int j = 0; j < height; ++j)
            {
                mazeArr[i][j] = 15;
            }
        }
        generateMaze();
        braidMaze(difficulty);
        
        maze.setMazeTiles(mazeArr);
    }
    
    private void generateMaze()
    {
        Stack <Point> mazeStack = new Stack<>();

        Point currentTile = new Point(rand.nextInt(width), rand.nextInt(height));
        
        ArrayList<Neighbour> validNeighbours = new ArrayList<>();
        
        
        mazeStack.push(currentTile);
        while(!mazeStack.empty())
        {
            currentTile = mazeStack.pop();
            validNeighbours = getValidNeighbours(currentTile);
            
            if (validNeighbours.size() != 0)
            {
                //vissza tesszük a currentTilet, mert újra venni kell majd egy szomszédját a jövőben
                mazeStack.push(currentTile);
                int randIndex = rand.nextInt(validNeighbours.size());
                Neighbour randomNeighbour = validNeighbours.get(randIndex);
                Point newTile = new Point(randomNeighbour.x(), randomNeighbour.y());
                mazeStack.push(newTile);
                
                //kivonjuk a megfelelő mennyiséget a 15 ből az alapján, hogy melyik oldalt hiányzik fal
                removeWall(currentTile.x(), currentTile.y(), randomNeighbour.x(), randomNeighbour.y(), randomNeighbour.dir());
            }
        }
        
        
    }
    
    private void removeWall(int fromX, int fromY, int toX, int toY, Direction direction) 
    {
        // Aktuális cellából kivonjuk az adott irányú falat
        this.mazeArr[fromX][fromY] -= direction.getWallBit();
    
        // A szomszédos cellából kivonjuk az ellentétes irányú falat
        this.mazeArr[toX][toY] -= direction.opposite().getWallBit();
    }
    
    private boolean checkTile(Point tileToCheck)
    {
        int x = tileToCheck.x();
        int y = tileToCheck.y();
        //ha az érték 15 akkor még nem visited (jobb oldalt ellenőrzöm, mert ha olyat vizsgálok ami a tömbön kívülre esik, akkor hibát kapnék az érték lekérésekor)
        if((x < 0 || x >= this.width || y < 0 || y >= this.height) || this.mazeArr[x][y] != 15)
        {
            return false;
        }
        return true;
    }

    //ezek nem a gráf csúcsának a szomszédjait, hanem egy adott csúcs szomszédos tilejait mind a 4 irányba a map-en
    private Neighbour[] getNeighbours(Point currentTile)
    {
        Neighbour[] neighbours = new Neighbour[4];
        int i = 0;
        for(Direction dir : Direction.values())
        {
            neighbours[i++] = new Neighbour(currentTile.x() + dir.getDx(), currentTile.y() + dir.getDy(), dir);
        }
        return neighbours;
    }
    //le ellenőrzöm a 4 környező tilet(meghívom rájuk a check tilet), majd a helyeseket behelyetem egy listába
    private ArrayList<Neighbour> getValidNeighbours(Point currentTile)
    {
        ArrayList<Neighbour> validNeighbours = new ArrayList<>();
        //lekerjük a szomszédos tileokat
        Neighbour[] neighbours = getNeighbours(currentTile);
        for(Neighbour neighbour : neighbours)
        {
            Point tileToCheck = new Point(neighbour.x(), neighbour.y());
            if(checkTile(tileToCheck))
            {
                // !!!! AZ i-T IS BELETESZEM A TÖMBBBE, AZ MONDJA MEG, HOGY MELYIK SZOMSZÉD !!!!
                // i=0 -> jobb, i=1 -> alsó i=2 -> bal i=3 -> felső
                validNeighbours.add(neighbour);
            }   
        }
        return validNeighbours;
    }


    private void braidMaze(Difficulty difficulty)
    {
        ArrayList<Point> deadEnds = new ArrayList<>();
        for(int i = 0; i < this.width; ++i)
        {
            for(int j = 0; j < this.height; ++j)
            {
                if (Integer.bitCount(this.mazeArr[i][j]) == 3)
                {
                    deadEnds.add(new Point(i,j));
                }
            }
        }
        Collections.shuffle(deadEnds, rand);
        for (Point deadEnd : deadEnds)
        {
            if(Integer.bitCount(this.mazeArr[deadEnd.x()][deadEnd.y()]) != 3)
            {
                continue;
            }
            Point previousPoint = deadEnd;
            Point currentPoint = previousPoint;
            Direction currentDirection = Direction.EAST;
            for(Direction dir : Direction.values())
            {
                if((dir.getWallBit() & mazeArr[deadEnd.x()][deadEnd.y()]) == 0)
                {
                    currentDirection = dir;
                }
            }
            
            for(int i = 1; i <= difficulty.getMaxDeadEndLength(); ++i)
            {

                ArrayList<Direction> possibleDirections = GraphUtils.openDirections(currentPoint,  mazeArr[currentPoint.x()][currentPoint.y()]);
                
                //pontosan két irányba lehet menni, úgyhogy kiválasztjuk azt amelyik nem visszafelé megy
                
                if(possibleDirections.get(0) == currentDirection.opposite())
                {
                    currentDirection = possibleDirections.get(1);
                    currentPoint = GraphUtils.getNextPointInDir(currentPoint, currentDirection);
                }
                else
                {
                    currentDirection = possibleDirections.get(0);
                    currentPoint = GraphUtils.getNextPointInDir(currentPoint, currentDirection);
                }
                    
                if(Integer.bitCount(this.mazeArr[currentPoint.x()][currentPoint.y()]) != 2)
                {
                    break;
                }
                
                if (i == difficulty.getMaxDeadEndLength())
                {
                    ArrayList<Direction> closedDirections = GraphUtils.closedDirections(currentPoint, mazeArr[currentPoint.x()][currentPoint.y()], this.width, this.height);
                    if (!closedDirections.isEmpty())
                    {
                        Direction randomDir = closedDirections.get(rand.nextInt(closedDirections.size()));
                        Point targetPoint = GraphUtils.getNextPointInDir(currentPoint, randomDir);
                        removeWall(currentPoint.x(), currentPoint.y(), targetPoint.x(), targetPoint.y(), randomDir);
                    }
                }
                previousPoint = currentPoint;
                
            }
        }
    }
    
}