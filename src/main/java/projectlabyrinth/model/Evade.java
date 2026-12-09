package projectlabyrinth.model;

import java.util.Random;


public class Evade 
{
    private final Random rand = new Random();
    private double cursorProgress;
    private double cursorSpeed;
    
    private static double WAIT_TIME = 1.5;
    private double waitProgress;
    private int safeZone;
    private boolean isStopped;
    
    public enum State
    {
        RUNNING,
        FAIL,
        SUCCESS;
    }
    
    private State currentState = State.RUNNING;
    
    public void updateCursor(double deltaTime)
    {
        if(currentState != State.RUNNING)
        {
            return;
        }
        //egyelőre fix a zóna 20%-a lesz ahol meg kell állítani a kurzort
        
        if (waitProgress < WAIT_TIME)
        {
            waitProgress += deltaTime;
        }
        else if(!isStopped)
        {
            cursorProgress = cursorProgress + cursorSpeed * deltaTime;
            if(cursorProgress>1)
            {
                currentState = State.FAIL;
            }
        }
        else
        {
            if(cursorProgress*100 >= safeZone && cursorProgress*100 <= safeZone + 20)
            {
                currentState = State.SUCCESS;
            }
            else
            {
                currentState = State.FAIL;
            }
        }
        
    }
    
    public Evade(double cursorSpeed)
    {
        this.safeZone = rand.nextInt(0, 80);
        this.waitProgress = 0;
        this.cursorProgress = 0; 
        this.cursorSpeed = cursorSpeed;
    }
    
    public void stopCursor()
    {
        if(!isStopped && waitProgress >= WAIT_TIME)
        {
            isStopped = true;
        }
    }

    public State getCurrentState() {
        return currentState;
    }

    public double getCursorProgress() {
        return cursorProgress;
    }

    public double getWaitProgress() {
        return waitProgress;
    }

    public int getSafeZone() {
        return safeZone;
    }
    
}
