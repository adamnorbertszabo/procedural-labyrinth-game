package projectlabyrinth.model;

public class Player 
{
    private final static double WALK_SPEED = 4.0;
    private final static double RUN_SPEED = 6.5;
    private Point position;
    private Point previousPos;
    private double moveProgress;
    
    private Direction currentDir;
    private Direction bufferedDir;
    //utolsó irány, amerre nézett a player (a kifulladt látómezőhöz kell)
    private Direction facingDir = Direction.EAST;
    
    private double currentSpeed;
    private boolean isSprinting;
    private boolean isEvading;
    
    //stamina
    private int maxStamina = 160;
    private double stamina = maxStamina;
    private double staminaRechargeRate = 40;
    private double staminaCost = 12;
    
    private boolean isDead = false;
    
    //evade
    private Evade activeEvade;
    //ha még van akkor evadelhet
    private int evadeCharges;
    private int maxEvadeCharges;
    private double evadeCursorSpeed;
    
    public Player(Point startPos, Difficulty difficulty)
    {
        this.maxEvadeCharges = difficulty.getMaxEvadeCharges();
        this.previousPos = startPos;
        this.position = startPos;
        this.moveProgress = 1.0;
        this.evadeCharges = maxEvadeCharges;
        this.evadeCursorSpeed = difficulty.getEvadeCursorSpeed();
    }
    
    public void requestDirection(Direction dir, int currentTileValue)
    {
        if(dir == null || isEvading)
        {
            return;
        }
        
        //ha épp két mező között vagyunk és az ellenkező irányt nyomjuk, azonnal visszafordulunk
        if(currentDir != null && dir == currentDir.opposite() && moveProgress < 1.0)
        {
            Point temp = position;
            position = previousPos;
            previousPos = temp;
            
            currentDir = dir;
            facingDir = currentDir;
            bufferedDir = null;
            moveProgress = 1.0 - moveProgress;
            return;
        }
        
        bufferedDir = dir;
    }
    
    public boolean canMove(int currentTileValue, Direction dir)
    {
        if(dir != null && (currentTileValue & dir.getWallBit()) == 0 && !isEvading)
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    public void setPlayerSprinting(boolean sprinting)
    {
        isSprinting = sprinting;
    }
    
    public void move(double deltaTime, int currentTileValue)
    {
        currentSpeed = isSprinting ? RUN_SPEED : WALK_SPEED;
        //a legelső lépés miatt kell (vagy ha eljutok a falig és lenullozódik a currentDir)
        if(currentDir == null && canMove(currentTileValue, bufferedDir))
        {
            currentDir = bufferedDir;
            facingDir = currentDir;
            bufferedDir = null;
            previousPos = position;
            moveProgress = 0.0;
            if(currentSpeed == RUN_SPEED) consumeStamina(staminaCost);
            nextStep();
            return;
        }
        
        if(currentDir == null)
        {
            return;
        }
        
        if(moveProgress >= 1.0)
        {
            moveProgress -= 1;
            changeDir(currentTileValue);
            
            if(canMove(currentTileValue, currentDir))
            {
                previousPos = position;
                
                //ha sprintel staminát veszít
                if(currentSpeed == RUN_SPEED)
                {
                    consumeStamina(staminaCost);
                }
                
                nextStep();
            }
            else
            {
                currentDir = null;
                moveProgress = 1;
                return;
            }
        }
        
        moveProgress += currentSpeed * deltaTime;
    }
    
    private void nextStep()
    {
        position = new Point(position.x() + currentDir.getDx(), position.y() + currentDir.getDy());
    }
    
    private void changeDir(int currentTileValue)
    {
        if(bufferedDir != null && (currentTileValue & bufferedDir.getWallBit()) == 0)
        {
            currentDir = bufferedDir;
            facingDir = currentDir;
            bufferedDir = null;
        }
    }
    
    public void evade()
    {
        if(isEvading)
        {
            return;
        }
        currentDir = null;
        bufferedDir = null;
        isSprinting = false;
        if(evadeCharges <= 0)
        {
            isDead = true;
            return;
        }
        else
        {
            useEvadeCharge();
            activeEvade = new Evade(evadeCursorSpeed);
            isEvading = true;
        }
    }
    
    public boolean updateEvade(double deltaTime)
    {
        if(activeEvade == null)
        {
            return false;
        }
        activeEvade.updateCursor(deltaTime);
        
        if(activeEvade.getCurrentState() == Evade.State.FAIL)
        {
            //új evadet indítok, ha nem sikerül, de van még charge, ezért nullra állítom a jelenlegit
            activeEvade = null;
            isEvading = false;
            if(evadeCharges > 0)
            {
                evade();
            }
            else
            {
                isDead = true;
            }
        }
        else if(activeEvade.getCurrentState() == Evade.State.SUCCESS)
        {
            //siker, úgyhogy kikapcsolom az evadet
            activeEvade = null;
            isEvading = false;
            return true;
        }
        return false;
    }
    
    public void evadeSuccess(Point moveTo)
    {
        this.position = moveTo;
        this.previousPos = moveTo;
        this.moveProgress = 1.0;
        this.currentDir = null;
        this.bufferedDir = null;
    }
    
    public void stopEvadeCursor()
    {
        if(activeEvade != null)
        {
            activeEvade.stopCursor();
        }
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
    
    public void consumeStamina(double amount)
    {
        this.stamina -= amount;
        if(stamina < 0) stamina = 0;
    }
    
    public void gainStamina(double deltaTime)
    {
        if(stamina < maxStamina && !isSprinting) this.stamina += staminaRechargeRate * deltaTime;
        if(stamina > maxStamina) stamina = maxStamina;
    }

    public void useEvadeCharge()
    {
       if(evadeCharges > 0) evadeCharges--;
    }
    
    public void gainEvadeCharge()
    {
        if(evadeCharges < maxEvadeCharges) evadeCharges++;
    }
    
    public Direction getFacingDir()
    {
        return facingDir;
    }

    public boolean isExhausted()
    {
        return stamina <= 0;
    }
        
    public Point getPosition() {
        return position;
    }

    public int getMaxStamina() {
        return maxStamina;
    }

    public void setMaxStamina(int maxStamina) {
        this.maxStamina = maxStamina;
    }

    public double getStamina() {
        return stamina;
    }

    public void setStamina(double stamina)
    {
        this.stamina = stamina;
    }

    public int getEvadeCharges() {
        return evadeCharges;
    }
    
    public void setEvadeCharges(int evadeCharges)
    {
        this.evadeCharges = evadeCharges;
    }
    

    public double getCurrentSpeed() {
        return currentSpeed;
    }

    public double getStaminaRechargeRate() {
        return staminaRechargeRate;
    }
        
    public double getWALK_SPEED()
    {
        return WALK_SPEED;
    }
    
    public double getRUN_SPEED()
    {
        return RUN_SPEED;
    }

    public boolean getIsDead() {
        return isDead;
    }

    public boolean getIsEvading() {
        return isEvading;
    }

    public Evade getActiveEvade() {
        return activeEvade;
    }
}