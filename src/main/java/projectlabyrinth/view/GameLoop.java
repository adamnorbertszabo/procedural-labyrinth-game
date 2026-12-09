package projectlabyrinth.view;

import projectlabyrinth.model.GameModel;
import java.awt.event.ActionEvent;
import javax.swing.JComponent;
import javax.swing.Timer;

public class GameLoop 
{
    private static final int DELAY_MS = 16;
    private static final double DELTA_TIME = 1.0 / 60;
    private final GameModel gameModel;
    private final JComponent renderTarget;
    private final Runnable onGameOver;
    private final Timer timer;
    
    public GameLoop(GameModel gameModel, JComponent renderTarget, Runnable onGameOver)
    {
        this.gameModel = gameModel;
        this.renderTarget = renderTarget;
        this.onGameOver = onGameOver;
        
        //DELAY_MS-nyi időközönként hívja az onTicket
        this.timer = new Timer(DELAY_MS, this::onTick);
    }
    
    public void start()
    {
        timer.start();
    }

    public void stop()
    {
        timer.stop();
    }
    
    private void onTick(ActionEvent e)
    {
        gameModel.update(DELTA_TIME);
        
        if(renderTarget != null)
        {
            renderTarget.repaint();
        }
        
        if(gameModel.getIsGameOver())
        {
            stop();
            if(onGameOver != null)
            {
                onGameOver.run();
            }
        }
    }
}