package projectlabyrinth.view;

import projectlabyrinth.model.Direction;
import projectlabyrinth.model.GameModel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GameController extends KeyAdapter
{
    private final GameModel gameModel;
    
    public GameController(GameModel gameModel)
    {
        this.gameModel = gameModel;
    }
    
    @Override
    public void keyPressed(KeyEvent e)
    {
        //ha Ctrl le van nyomva (pl. Ctrl+S mentéshez), ne mozogjon a karakter
        if (e.isControlDown())
        {
            return;
        }
        int key = e.getKeyCode();

        //pause ki-be kapcsolása P vagy ESC gombbal
        if (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE)
        {
            gameModel.togglePause();
            return;
        }

        //szünet alatt ne reagáljon a mozgásra és a többi gombra
        if (gameModel.isPaused())
        {
            return;
        }

        switch(key)
        {
            case KeyEvent.VK_W -> gameModel.requestDirChange(Direction.NORTH);
            case KeyEvent.VK_D -> gameModel.requestDirChange(Direction.EAST);
            case KeyEvent.VK_S -> gameModel.requestDirChange(Direction.SOUTH);
            case KeyEvent.VK_A -> gameModel.requestDirChange(Direction.WEST);
            
            //nyilak
            case KeyEvent.VK_UP -> gameModel.requestDirChange(Direction.NORTH);
            case KeyEvent.VK_RIGHT -> gameModel.requestDirChange(Direction.EAST);
            case KeyEvent.VK_DOWN -> gameModel.requestDirChange(Direction.SOUTH);
            case KeyEvent.VK_LEFT -> gameModel.requestDirChange(Direction.WEST);
            
            //sprint indítása
            case KeyEvent.VK_SHIFT -> gameModel.requestSprint(true);
            
            //evadeCursor megállítása
            case KeyEvent.VK_SPACE -> gameModel.requestCursorStop();
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e)
    {
        //sprint megállítása
        if (e.getKeyCode() == KeyEvent.VK_SHIFT) gameModel.requestSprint(false);
    }
}