package projectlabyrinth.model;

import java.util.ArrayList;
import java.util.Random;

public class MazePopulator {


    Random rand = new Random();
    private Point playerSpawn;
    private Point exit;
    private ArrayList<Point> enemySpawns;
    private ArrayList<Point> keyPositions;
    
    public MazePopulator(Difficulty difficulty, Maze maze)
    {
        //beállítjuk a maze értékeit az itt kiszámolt értékekre
        keyPositions = keysSpawn(difficulty.getKeys(), maze.getMazeTiles());
        maze.setKeyPositions(keyPositions);
        exit = exit(difficulty, maze.getMazeTiles());
        maze.setExit(exit);
        playerSpawn = playerSpawn(difficulty, maze.getMazeTiles());
        maze.setPlayerSpawn(playerSpawn);
        enemySpawns = enemySpawn(difficulty.getEnemies(), maze.getMazeTiles());
        maze.setEnemySpawns(enemySpawns);

    }

    private ArrayList<Point> keysSpawn(int keyCount, int[][] mazeTiles)
    {
        
        ArrayList<Point> keySpawns = new ArrayList<>();
        
        ArrayList<Point> possibleKeyPositions = new ArrayList<>();
        
        //átalakítom a mazeTilest Point-okká
        for(int i = 0; i < mazeTiles.length; ++i)
        {
            for(int j = 0; j < mazeTiles[0].length; ++j)
            {
                possibleKeyPositions.add(new Point(i,j));
            }
        }
        
        ArrayList<Point> pointsToBeRemoved = new ArrayList<>();
        for(int i = 0; i < keyCount; ++i)
        {
            if(possibleKeyPositions.isEmpty())
            {
                break;
            }
            Point randomPos = possibleKeyPositions.get(rand.nextInt(possibleKeyPositions.size()));
            keySpawns.add(randomPos);
            
            // A 3-AS RÁDIUSZ EGYELŐRE MARAD HARDCODED
            pointsToBeRemoved.addAll(positionsInRadius(randomPos, 3));
            possibleKeyPositions.removeAll(pointsToBeRemoved);
            
        }
        return keySpawns;
    }
    
    private ArrayList<Point> positionsInRadius(Point point, int radius)
    {
        ArrayList<Point> positions = new ArrayList<>();
        
        int startX = point.x()-radius;
        int startY = point.y()-radius;
        
        int endX = point.x()+radius;
        int endY = point.y()+radius;
        
        for(int i =  startX; i <= endX; ++i)
        {
            for(int j = startY; j <= endY; ++j)
            {
                positions.add(new Point(i, j));
            }
        }
        
        return positions;
    }
    

    

    //az exit a legtávolabbi külső pont a kulcsok súlypontjához képest
    private Point exit(Difficulty difficulty, int[][] mazeTiles)
    {
        if(difficulty == Difficulty.EASY)
        {
            return new Point(mazeTiles.length-1, 0);
        }
        
        Point centroid = GraphUtils.calculateCentroid(getKeyPositions());
        return furthestEdgePointToPoint(centroid, null, mazeTiles);
    }
    //az excluded azért kell, hogy a spawn biztos ne legyen ugyan ott ahol az exit
    private Point furthestEdgePointToPoint(Point from, Point excludedPoint, int [][] mazeTiles)
    {
        ArrayList<Point> edgePositions = GraphUtils.edgePositions(mazeTiles);
        int maxDist = -1;
        Point furthest = null;
        for(Point edgePos : edgePositions)
        {
            if(edgePos.equals(excludedPoint))
            {
                continue;
            }
            int dist = GraphUtils.closestDist(from, edgePos, mazeTiles);
            if(dist > maxDist)
            {
                maxDist = dist;
                furthest = edgePos;
            }
        }
        return furthest;
    }
    private Point playerSpawn(Difficulty difficulty, int[][] mazeTiles)
    {
        if(difficulty == Difficulty.EASY)
        {
            return new Point(0, mazeTiles[0].length-1);
        }
        
        ArrayList<Point> exitPlusKeys = new ArrayList<>();
        exitPlusKeys.add(exit);
        exitPlusKeys.addAll(getKeyPositions());
        Point centroid = GraphUtils.calculateCentroid(exitPlusKeys);
        return furthestEdgePointToPoint(centroid, exit, mazeTiles); 
    }
    
    private ArrayList<Point> enemySpawn(int enemyCount, int[][] mazeTiles)
    {
        ArrayList<Point> enemySpawns = new ArrayList<>();
        
        ArrayList<Point> possibleEnemyPositions = new ArrayList<>();
        
        //átalakítom a mazeTilest Point-okká
        for(int i = 0; i < mazeTiles.length; ++i)
        {
            for(int j = 0; j < mazeTiles[0].length; ++j)
            {
                possibleEnemyPositions.add(new Point(i,j));
            }
        }
        possibleEnemyPositions.removeAll(positionsInRadius(getPlayerSpawn(), 5));
        
        ArrayList<Point> pointsToBeRemoved = new ArrayList<>();
        for(int i = 0; i < enemyCount; ++i)
        {
            //ha már nincs hely kihagyom
            if (possibleEnemyPositions.isEmpty()) 
            {
                break;
            }
            Point randomPos = possibleEnemyPositions.get(rand.nextInt(possibleEnemyPositions.size()));
            enemySpawns.add(randomPos);
            
            // A 3-AS RÁDIUSZ EGYELŐRE MARAD HARDCODED
            pointsToBeRemoved.addAll(positionsInRadius(randomPos, 3));
            possibleEnemyPositions.removeAll(pointsToBeRemoved);
            
        }
        return enemySpawns;
    }

    public Point getPlayerSpawn() {
        return playerSpawn;
    }

    public Point getExit() {
        return exit;
    }

    public ArrayList<Point> getEnemySpawns() {
        return enemySpawns;
    }

    public ArrayList<Point> getKeyPositions() {
        return keyPositions;
    }
}

