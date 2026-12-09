package projectlabyrinth.view;

import java.awt.CardLayout;
import java.awt.event.KeyEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import projectlabyrinth.model.Difficulty;
import projectlabyrinth.model.GameModel;
import projectlabyrinth.model.HighScoreDto;
import projectlabyrinth.model.Leaderboard;
import projectlabyrinth.model.SaveManager;
import projectlabyrinth.model.SavedGame;
import projectlabyrinth.model.StorageException;

public class MainFrame extends JFrame
{
    //a CardLayout kártyáinak nevei, ezekkel váltunk a főmenü és a játék között
    private static final String CARD_MENU = "MENU";
    private static final String CARD_GAME = "GAME";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cardLayout);
    private final Sprites sprites;
    private final SaveManager saveManager;
    private final Leaderboard leaderboard;
    private final MainMenuPanel menuPanel;

    private GameModel currentModel;
    private GameView currentGameView;
    private GameLoop currentGameLoop;

    public MainFrame(Sprites sprites, SaveManager saveManager, Leaderboard leaderboard)
    {
        super("Project Labyrinth");
        this.sprites = sprites;
        this.saveManager = saveManager;
        this.leaderboard = leaderboard;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 680);
        //képernyő közepére igazítja az ablakot
        setLocationRelativeTo(null);

        setJMenuBar(createMenuBar());

        //a főmenünek átadjuk a két callbacket: mi történjen indításkor és betöltéskor
        menuPanel = new MainMenuPanel(
            sprites,
            this::startNewGame,
            this::loadSavedGame
        );

        cardsPanel.add(menuPanel, CARD_MENU);
        add(cardsPanel);

        //induláskor egyből betöltjük a ranglistát és a mentéseket a főmenübe
        refreshMainMenuData();
        cardLayout.show(cardsPanel, CARD_MENU);
    }

    //felső menüsáv a gyorsbillentyűkkel (Ctrl = Control)
    private JMenuBar createMenuBar()
    {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");

        JMenuItem newGameItem = new JMenuItem("New game");
        newGameItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK));
        //ha a menüben üres a névmező, de már fut egy játék, átvesszük onnan a játékosnevet
        newGameItem.addActionListener(e -> {
            String name = menuPanel.getPlayerName();
            if (name.isEmpty() && currentModel != null)
            {
                name = currentModel.getPlayerName();
            }
            startNewGame(name, menuPanel.getSelectedDifficulty());
        });

        JMenuItem saveGameItem = new JMenuItem("Save game");
        saveGameItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        saveGameItem.addActionListener(e -> saveCurrentGame());

        JMenuItem loadGameItem = new JMenuItem("Load game");
        loadGameItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, KeyEvent.CTRL_DOWN_MASK));
        loadGameItem.addActionListener(e -> chooseAndLoadGame());

        JMenuItem highScoresItem = new JMenuItem("High scores");
        highScoresItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, KeyEvent.CTRL_DOWN_MASK));
        highScoresItem.addActionListener(e -> showHighScores());

        JMenuItem mainMenuItem = new JMenuItem("Main menu");
        mainMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_M, KeyEvent.CTRL_DOWN_MASK));
        mainMenuItem.addActionListener(e -> showMainMenu());

        gameMenu.add(newGameItem);
        gameMenu.add(saveGameItem);
        gameMenu.add(loadGameItem);
        gameMenu.addSeparator();
        gameMenu.add(highScoresItem);
        gameMenu.addSeparator();
        gameMenu.add(mainMenuItem);

        menuBar.add(gameMenu);
        return menuBar;
    }

    //új játék indítása a megadott névvel és nehézséggel
    private void startNewGame(String playerName, Difficulty difficulty)
    {
        //név nélkül nem engedjük elindítani
        if (playerName == null || playerName.trim().isEmpty())
        {
            JOptionPane.showMessageDialog(
                this,
                "Add meg a neved a játék indításához!",
                "Hiányzó név",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        startGameWithModel(new GameModel(playerName.trim(), difficulty));
    }

    //aktuális játékállás elmentése az adatbázisba (package-private, hogy a GameView pause gombja is elérje)
    void saveCurrentGame()
    {
        if (currentModel == null || currentModel.getIsGameOver())
        {
            JOptionPane.showMessageDialog(
                this,
                "Nincs folyamatban lévő játék, amit el lehetne menteni.",
                "Mentés",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        //amíg nyitva a mentés ablak, megállítjuk a játékot, hogy ne kapjon el közben egy enemy
        boolean wasPaused = currentModel.isPaused();
        currentModel.setPaused(true);

        String saveName = (String) JOptionPane.showInputDialog(
            this,
            "Add meg a mentés nevét:",
            "Játék mentése",
            JOptionPane.PLAIN_MESSAGE,
            null,
            null,
            currentModel.getPlayerName()
        );

        if (saveName != null && !saveName.trim().isEmpty())
        {
            try
            {
                saveManager.save(currentModel.toSavedGame(saveName.trim()));
                refreshMainMenuData();
                JOptionPane.showMessageDialog(
                    this,
                    "A játék sikeresen elmentve: " + saveName.trim(),
                    "Mentés",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
            catch (StorageException | IllegalArgumentException ex) //ex = exception (kivétel)
            {
                JOptionPane.showMessageDialog(
                    this,
                    "Hiba a mentés során: " + ex.getMessage(),
                    "Hiba",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }

        //visszaállítjuk az eredeti pause állapotot és visszavesszük a fókuszt a játékpanelre
        currentModel.setPaused(wasPaused);
        if (currentGameView != null)
        {
            currentGameView.requestFocusInWindow();
        }
    }

    //mentés kiválasztása legördülő listából (felső menüből hívva)
    private void chooseAndLoadGame()
    {
        try
        {
            List<String> saves = saveManager.listSaveNames();
            if (saves.isEmpty())
            {
                JOptionPane.showMessageDialog(
                    this,
                    "Nincs még elmentett játék.",
                    "Betöltés",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            String selected = (String) JOptionPane.showInputDialog(
                this,
                "Válassz egy mentést:",
                "Játék betöltése",
                JOptionPane.PLAIN_MESSAGE,
                null,
                saves.toArray(),
                saves.get(0)
            );

            if (selected != null)
            {
                loadSavedGame(selected);
            }
        }
        catch (StorageException ex)
        {
            JOptionPane.showMessageDialog(
                this,
                "Nem sikerült lekérni a mentéseket: " + ex.getMessage(),
                "Hiba",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    //mentett játék betöltése név alapján (főmenüből és a felső menüs listából is ez fut le)
    private void loadSavedGame(String saveName)
    {
        if (saveName == null || saveName.trim().isEmpty())
        {
            chooseAndLoadGame();
            return;
        }

        try
        {
            SavedGame saved = saveManager.load(saveName.trim());
            if (saved == null)
            {
                JOptionPane.showMessageDialog(
                    this,
                    "Nem található ilyen nevű mentés: " + saveName,
                    "Betöltés",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            startGameWithModel(new GameModel(saved));
        }
        catch (StorageException ex)
        {
            JOptionPane.showMessageDialog(
                this,
                "Hiba a betöltés során: " + ex.getMessage(),
                "Hiba",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

   //top 10 ranglista megjelenítése modális ablakban (dto = Data Transfer Object)
    private void showHighScores()
    {
        //ha épp fut játék, megállítjuk, amíg nyitva van a ranglista
        boolean hasActiveGame = (currentModel != null && !currentModel.getIsGameOver());
        boolean wasPaused = hasActiveGame && currentModel.isPaused();
        if (hasActiveGame)
        {
            currentModel.setPaused(true);
        }

        try
        {
            List<HighScoreDto> scores = leaderboard.top(10);
            HighScoresDialog dialog = new HighScoresDialog(this, scores);
            dialog.setVisible(true);
        }
        catch (StorageException ex)
        {
            JOptionPane.showMessageDialog(
                this,
                "Nem sikerült betölteni a ranglistát: " + ex.getMessage(),
                "Hiba",
                JOptionPane.ERROR_MESSAGE
            );
        }

        //visszaállítjuk az eredeti pause állapotot és a fókuszt
        if (hasActiveGame)
        {
            currentModel.setPaused(wasPaused);
            if (currentGameView != null)
            {
                currentGameView.requestFocusInWindow();
            }
        }
    }

    //közös indító új és betöltött játékhoz is: lecseréli a nézetet és elindítja a game loopot
    private void startGameWithModel(GameModel model)
    {
        stopCurrentLoop();

        currentModel = model;
        GameView newView = new GameView(currentModel, sprites, this);
        newView.addKeyListener(new GameController(currentModel));

        showGameCard(newView);

        currentGameLoop = new GameLoop(currentModel, currentGameView, this::handleGameOver);
        currentGameLoop.start();
    }

    //game over: automatikusan elmenti az eredményt a ranglistába, majd visszalép a főmenübe
    private void handleGameOver()
    {
        try
        {
            leaderboard.save(
                currentModel.getPlayerName(),
                currentModel.getStreak(),
                currentModel.getElapsedTime()
            );
        }
        catch (StorageException | IllegalArgumentException ex)
        {
            JOptionPane.showMessageDialog(
                this,
                "Nem sikerült elmenteni az eredményt a ranglistába: " + ex.getMessage(),
                "Hiba",
                JOptionPane.ERROR_MESSAGE
            );
        }

        JOptionPane.showMessageDialog(
            this,
            String.format(
                "Vége a játéknak!\nJátékos: %s\nStreak: %d\nIdő: %s\nNehézség: %s",
                currentModel.getPlayerName(),
                currentModel.getStreak(),
                currentModel.getFormattedPlayTime(),
                currentModel.getCurrentDifficulty()
            ),
            "Game Over",
            JOptionPane.INFORMATION_MESSAGE
        );

        showMainMenu();
    }

    //átvált a játéktér kártyára és fókuszt ad neki, hogy menjen a billentyűzet
    private void showGameCard(GameView gameView)
    {
        if (currentGameView != null)
        {
            cardsPanel.remove(currentGameView);
        }

        currentGameView = gameView;
        cardsPanel.add(currentGameView, CARD_GAME);

        cardsPanel.revalidate();
        cardsPanel.repaint();
        cardLayout.show(cardsPanel, CARD_GAME);
        currentGameView.requestFocusInWindow();
    }

    //visszalépés a főmenübe (package-private, hogy a GameView pause gombja is elérje)
    void showMainMenu()
    {
        stopCurrentLoop();
        refreshMainMenuData();
        cardLayout.show(cardsPanel, CARD_MENU);
    }

    //feltölti a főmenü ranglistáját és a mentett játékok táblázatát az adatbázisból
    private void refreshMainMenuData()
    {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        try
        {
            List<HighScoreDto> scores = leaderboard.top(10);
            List<Object[]> rows = new ArrayList<>();
            for (HighScoreDto dto : scores)
            {
                //mins = minutes (percek), secs = seconds (másodpercek)
                int mins = (int) (dto.playTimeSeconds() / 60);
                int secs = (int) (dto.playTimeSeconds() % 60);
                String timeStr = String.format("%d:%02d", mins, secs);

                rows.add(new Object[]
                {
                    dto.rank(),
                    dto.name(),
                    dto.streak(),
                    timeStr,
                    dto.createdAt().format(dateFormat)
                });
            }
            menuPanel.setLeaderboardEntries(rows);
        }
        catch (StorageException ex)
        {
            System.err.println("Nem sikerült frissíteni a főmenü ranglistáját: " + ex.getMessage());
        }

        try
        {
            List<String> saveNames = saveManager.listSaveNames();
            List<Object[]> saveRows = new ArrayList<>();
            for (String name : saveNames)
            {
                SavedGame saved = saveManager.load(name);
                if (saved != null)
                {
                    int mins = (int) (saved.playTimeSeconds() / 60);
                    int secs = (int) (saved.playTimeSeconds() % 60);
                    String timeStr = String.format("%d:%02d", mins, secs);

                    saveRows.add(new Object[]
                    {
                        saved.saveName(),
                        saved.playerName(),
                        saved.difficulty(),
                        saved.streak(),
                        timeStr,
                        saved.savedAt().format(dateFormat)
                    });
                }
            }
            menuPanel.setSavedGames(saveRows);
        }
        catch (StorageException ex)
        {
            System.err.println("Nem sikerült frissíteni a mentések listáját: " + ex.getMessage());
        }
    }

    //leállítja a futó időzítőt (ha van), hogy ne fusson a háttérben
    private void stopCurrentLoop()
    {
        if (currentGameLoop != null)
        {
            currentGameLoop.stop();
            currentGameLoop = null;
        }
    }
}