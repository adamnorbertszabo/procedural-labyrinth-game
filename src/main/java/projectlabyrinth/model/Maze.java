package projectlabyrinth.model;

import java.util.ArrayList;



// a játék indításáért felelős függvény fogja létrehozni, a generator és a populator megkapja a példányt és set-teli a adattagjait
public class Maze {
 
    private Difficulty difficulty;
    private int[][] mazeTiles;
    
    private Point playerSpawn;
    private Point exit;
    private ArrayList<Point> enemySpawns;
    private ArrayList<Point> keyPositions;
    
    //alapértelmezett konstruktor új pálya generálásához
    public Maze()
    {
    }

    //mentett pálya visszaállításához
    public Maze(int[][] mazeTiles, Point playerSpawn, Point exit, ArrayList<Point> keyPositions)
    {
        this.mazeTiles = mazeTiles;
        this.playerSpawn = playerSpawn;
        this.exit = exit;
        this.keyPositions = keyPositions;
        this.enemySpawns = new ArrayList<>();
    }
    
    public int getMazeTileValue(Point mazeTile)
    {
        return mazeTiles[mazeTile.x()][mazeTile.y()];
    }
    
    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int[][] getMazeTiles() {
        return mazeTiles;
    }

    public void setMazeTiles(int[][] mazeTiles) {
        this.mazeTiles = mazeTiles;
    }

    public Point getPlayerSpawn() {
        return playerSpawn;
    }

    
    public void setPlayerSpawn(Point playerSpawn) {
        this.playerSpawn = playerSpawn;
    }

    public Point getExit() {
        return exit;
    }

    public void setExit(Point exit) {
        this.exit = exit;
    }

    public ArrayList<Point> getEnemySpawns() {
        return enemySpawns;
    }

    public void setEnemySpawns(ArrayList<Point> enemySpawns) {
        this.enemySpawns = enemySpawns;
    }

    public ArrayList<Point> getKeyPositions() {
        return keyPositions;
    }

    //mazePopulator intézi
    public void setKeyPositions(ArrayList<Point> keyPositions) {
        this.keyPositions = keyPositions;
    }
  
}
