package projectlabyrinth.model;

import java.util.ArrayList;
import java.util.Random;


public class Enemy 
{
    private final Random rand = new Random();
    private final static double PATROL_SPEED = 2.5;
    private final static double CHASE_SPEED = 5.0;
    
    private Maze maze;
    
    private double stunTimer = 0;
    
    //egyelőre nem a nehézségtől fog függeni
    private double maxStunTime = 1.5;
    private Point position;
    private Direction currentDir = null;
    private Point previousPos;
    
    private double moveProgress = 0;
    
    //ahol utoljára látta a playert, és hogy merre ment a player (ha kanyarban szökött el)
    private Point playerLastPos = null;
    private Direction playerLastDir = null;
    
    //line of sight hossza
    private int los = 4;
    
    private boolean isChasing;
    
    
    // a pozíciót majd a spawnoláskor átadom
    public Enemy(Maze maze, Point pos)
    {
        this.maze = maze;
        this.position = pos;
        this.previousPos = pos;
    }
    public void move(double deltaTime, Point playerPos)
    {
        if(isStunned())
        {
            stunTimer -= deltaTime;
            return;
        }
        double currentSpeed = PATROL_SPEED;
        
        //megnézzűk, hogy az enemy rálát-e a playerre
        lineOfSight(playerPos, los);
        if(isChasing || playerLastPos != null)
        {
            currentSpeed = CHASE_SPEED;
        }
        else
        {
            currentSpeed = PATROL_SPEED;
        }
        
        moveProgress += currentSpeed * deltaTime;
        
        if(moveProgress >= 1.0)
        {
            moveProgress -= 1;
            previousPos = position;
            Direction nextDir = null;
            //üldözi a playert
            if(isChasing)
            {
                nextDir = GraphUtils.directionTo(position, playerPos);
            }
            //nem üldözi a playert, de megvan az utolsó pozíció ahol látta, és már oda is ért
            else if(playerLastPos != null && position.equals(playerLastPos))
            {
                //lenullázom a player utolsó line of sightban levő pozícióját, mert oda értem
                playerLastPos = null;
                
                // ha tudja a player utolsó menetirányát és ha ott nincs fal akkor arra megy tovább
                if(playerLastDir != null && ((maze.getMazeTiles()[position.x()][position.y()] & playerLastDir.getWallBit()) == 0))
                {
                    nextDir = playerLastDir;
                }
                playerLastDir = null;
            }
            //ha tudjuk az utolsó pozíciót és még nem vagyunk ott
            else if(playerLastPos != null)
            {
                nextDir = GraphUtils.directionTo(position, playerLastPos);
            }
            
            if(nextDir == null && !position.equals(playerPos))
            {
                if (currentDir != null && (maze.getMazeTiles()[position.x()][position.y()] & currentDir.getWallBit()) == 0)
                {
                    nextDir = currentDir;
                }
                else
                {
                    nextDir = chooseRandomDir();
                }
            }
            if(nextDir != null)
            {
                currentDir = nextDir;
                position = GraphUtils.getNextPointInDir(position, currentDir);
            }
            else
            {
                moveProgress = 1.0;
            }
            
        }
        
    }
    
    public void stun(double stunTimer)
    {
        this.stunTimer = stunTimer;
        
        //elvakítom az ellenfelet
        this.isChasing = false;
        this.playerLastDir = null;
        this.playerLastPos = null;
        this.previousPos = this.position;
        this.moveProgress = 1.0;
    }
    
    public boolean isStunned()
    {
        return stunTimer > 0;
    }
    
    public Direction chooseRandomDir()
    {
        ArrayList<Direction> openDirections = GraphUtils.openDirections(position, maze.getMazeTiles()[position.x()][position.y()]);
        return openDirections.get(rand.nextInt(openDirections.size()));
    }
    
    // ezt érdemes lenne csak egy lépés befejezésekor lefuttatni?
    public void lineOfSight(Point playerPos, int lineOfSight)
    {
        //ez lehet, hogy nem fog kelleni, mert amikor egymáson vannak akkor a kitérős játékmechanika lesz
        if (position.equals(playerPos)) 
        {
            isChasing = true;
            return;
        }
        
        if(playerPos.x() == position.x() || playerPos.y() == position.y())
        {
            Direction dirToPlayer = GraphUtils.directionTo(position, playerPos);
            Point currentStepToPlayer = position;
            for(int i = 0; i < lineOfSight; ++i)
            {
                if((maze.getMazeTiles()[currentStepToPlayer.x()][currentStepToPlayer.y()] & dirToPlayer.getWallBit()) == 0)
                {
                    currentStepToPlayer = GraphUtils.getNextPointInDir(currentStepToPlayer, dirToPlayer);
                    if(currentStepToPlayer.equals(playerPos))
                    {
                        isChasing = true;
                        playerLastPos = playerPos;
                        playerLastDir = null;
                        return;
                    }
                }
                else
                {
                    isChasing = false;
                    break;
                }
            }
        }
        isChasing = false;
        // majd vissza kell állítani nullra, hogy csak egyszerr fusson le, akkor amikor elveszti a playert
        if(playerLastPos != null && playerLastDir == null)
        {
            playerLastDir = GraphUtils.directionTo(playerLastPos, playerPos);
        }
    }
    
    public void evadeSuccess(Point moveTo)
    {
        stun(maxStunTime);
        this.position = moveTo;
        this.previousPos = moveTo;
        this.moveProgress = 1.0;
        this.currentDir = null;
    }

    public double getRenderX()
    {
        double t = Math.min(1.0, moveProgress);
        return previousPos.x() + (position.x() - previousPos.x()) * t;
    }
    
    public double getRenderY()
    {
        double t = Math.min(1.0, moveProgress);
        return previousPos.y() + (position.y() - previousPos.y()) * t;
    }
    
    public Point getPosition() {
        return position;
    }

    public void setPosition(Point position) {
        this.position = position;
    }

    public int getLos() {
        return los;
    }

    public boolean getIsChasing() {
        return isChasing;
    }
    
    
    
}
