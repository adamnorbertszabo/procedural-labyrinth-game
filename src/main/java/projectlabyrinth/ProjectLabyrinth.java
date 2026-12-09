package projectlabyrinth;

import javax.swing.SwingUtilities;
import projectlabyrinth.db.JdbcHighScoreRepository;
import projectlabyrinth.db.JdbcSaveRepository;
import projectlabyrinth.model.Leaderboard;
import projectlabyrinth.model.SaveManager;
import projectlabyrinth.view.MainFrame;
import projectlabyrinth.view.Sprites;

public class ProjectLabyrinth
{
    public static void main(String[] args)
    {
        //az adatbázis réteget csak itt példányosítjuk, a view nem lát SQL-t
        SaveManager saveManager = new SaveManager(new JdbcSaveRepository());
        Leaderboard leaderboard = new Leaderboard(new JdbcHighScoreRepository());

        //GUI indítása a Swing szálon
        SwingUtilities.invokeLater(() -> {
        MainFrame frame = new MainFrame(new Sprites(), saveManager, leaderboard);
        frame.setVisible(true);
        });
    }
}