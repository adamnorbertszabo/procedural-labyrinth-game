package projectlabyrinth.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class GameModel
{
    //pálya és entitások
    private Maze maze;
    private Player player;
    private ArrayList<Point> collectedKeys = new ArrayList<>();
    private ArrayList<Enemy> enemies = new ArrayList<>();

    //játékos és menet adatai
    private String playerName;
    private Difficulty currentDifficulty;
    private double elapsedTime;
    //ez azt számolja, hogy hány pályát sikerült egymás után kivinni
    private int streak;

    //játékállapot flagek
    private boolean isGameOver = false;
    private boolean exitOpen = false;
    private boolean isPaused = false;
    private boolean isEvading = false;
    private Enemy enemyStartedEvade = null;

    //új játék indítása
    public GameModel(String playerName, Difficulty difficulty)
    {
        this.playerName = playerName;
        this.currentDifficulty = difficulty;
        startNewGame();
        this.player = new Player(maze.getPlayerSpawn(), currentDifficulty);
    }

    //mentett játék visszatöltése adatbázisból
    public GameModel(SavedGame saved)
    {
        this.playerName = saved.playerName();
        this.currentDifficulty = saved.difficulty();
        this.streak = saved.streak();
        this.elapsedTime = saved.playTimeSeconds();

        //pálya visszaépítése a mentett adatokból
        this.maze = new Maze(
            saved.mazeTiles(),
            saved.playerSpawn(),
            saved.exit(),
            new ArrayList<>(saved.keyPositions())
        );

        //kulcsok és kijárat állapotának visszaállítása
        this.collectedKeys = new ArrayList<>(saved.collectedKeys());
        this.exitOpen = (maze.getKeyPositions().size() == collectedKeys.size());

        //player visszaállítása a mentett pozícióval, staminával és evade töltettel
        this.player = new Player(saved.playerPos(), currentDifficulty);
        this.player.setStamina(saved.playerStamina());
        this.player.setEvadeCharges(saved.playerEvadeCharges());

        //enemyk visszaállítása a mentett pozícióikra
        this.enemies.clear();
        for (Point enemyPos : saved.enemyPositions())
        {
            this.enemies.add(new Enemy(maze, enemyPos));
        }
    }

    // --- pályagenerálás ---

    private void startNewGame()
    {
        generateMaze();
    }

    private void generateMaze()
    {
        enemies.clear();
        collectedKeys.clear();
        this.maze = new Maze();
        //a konstruktorokban meghívódnak a generálásért felelős függvények
        new MazeGenerator(currentDifficulty, maze);
        new MazePopulator(currentDifficulty, maze);

        ArrayList<Point> enemySpawns = maze.getEnemySpawns();
        for (Point enemySpawn : enemySpawns)
        {
            enemies.add(new Enemy(maze, enemySpawn));
        }
    }

    // --- játékciklus és játékállapot ---

    //egy frame frissítése: idő, evade, kulcsok, mozgások, ütközések és győzelem
    public void update(double deltaTime)
    {
        if (isGameOver || isPaused)
        {
            return;
        }
        elapsedTime += deltaTime;

        //ha épp menekülés (evade) minijáték fut, csak azt frissítjük
        if (isEvading)
        {
            if (player.updateEvade(deltaTime))
            {
                //sikeres menekülés: helyet cserélnek és az enemy stunnolódik
                Point lastPlayerPos = player.getPosition();
                player.evadeSuccess(enemyStartedEvade.getPosition());
                enemyStartedEvade.evadeSuccess(lastPlayerPos);
                enemyStartedEvade = null;
                isEvading = false;
            }
            else if (player.getIsDead())
            {
                enemyStartedEvade = null;
                isEvading = false;
                gameLost();
            }
            return;
        }

        //kulcsok felvétele
        for (Point keyPos : maze.getKeyPositions())
        {
            if (player.getPosition().equals(keyPos) && !collectedKeys.contains(keyPos))
            {
                collectedKeys.add(keyPos);
            }
        }

        //player mozgása és stamina töltődése
        movePlayer(deltaTime);
        player.gainStamina(deltaTime);

        //enemyk mozgása és elkapás ellenőrzése
        for (Enemy enemy : enemies)
        {
            enemy.move(deltaTime, player.getPosition());
            //az enemy csak akkor evadel, ha nincs stunnolva
            if (!enemy.isStunned() && player.getPosition().equals(enemy.getPosition()))
            {
                player.evade();
                if (player.getIsDead())
                {
                    gameLost();
                    return;
                }
                if (player.getIsEvading())
                {
                    enemyStartedEvade = enemy;
                    isEvading = true;
                    return;
                }
            }
        }

        //exit kinyitása, ha minden kulcs megvan
        if (maze.getKeyPositions().size() == collectedKeys.size())
        {
            exitOpen = true;
        }

        //egy pálya kivitele
        if (exitOpen && player.getPosition().equals(maze.getExit()))
        {
            gameWon();
        }
    }

    public void movePlayer(double deltaTime)
    {
        player.move(deltaTime, maze.getMazeTileValue(player.getPosition()));
    }

    //pálya teljesítése: streak nő, új pálya generálása, player az új spawnra kerül
    public void gameWon()
    {
        streak++;
        player.gainEvadeCharge();
        enemyStartedEvade = null;
        isEvading = false;
        startNewGame();
        exitOpen = false;
        //technikailag azt csinálja ami kell nekem, beállítja a player pozícióját az új spawnra
        player.evadeSuccess(maze.getPlayerSpawn());
    }

    //majd az adatbázisban el kell menteni a scoret, és kilépni a menübe
    public void gameLost()
    {
        isGameOver = true;
    }

    // --- mentés ---

    //összecsomagolja az aktuális teljes játékállást adatbázisba mentéshez
    public SavedGame toSavedGame(String saveName)
    {
        List<Point> enemyPositions = new ArrayList<>();
        for (Enemy enemy : enemies)
        {
            enemyPositions.add(enemy.getPosition());
        }

        return new SavedGame(
            saveName,
            playerName,
            currentDifficulty,
            streak,
            elapsedTime,
            maze.getMazeTiles(),
            maze.getPlayerSpawn(),
            maze.getExit(),
            new ArrayList<>(maze.getKeyPositions()),
            new HashSet<>(collectedKeys),
            player.getPosition(),
            player.getStamina(),
            player.getEvadeCharges(),
            enemyPositions,
            LocalDateTime.now()
        );
    }

    // --- pause ---

    public boolean isPaused()
    {
        return isPaused;
    }

    public void setPaused(boolean paused)
    {
        this.isPaused = paused;
    }

    public void togglePause()
    {
        if (!isGameOver)
        {
            this.isPaused = !this.isPaused;
        }
    }

    // --- controller hívások ---
    //azért kell, hogy ne kelljen a playerről tudjon a controller

    public void requestDirChange(Direction dir)
    {
        if (!isGameOver && !isEvading)
        {
            player.requestDirection(dir, maze.getMazeTileValue(player.getPosition()));
        }
    }

    public void requestSprint(boolean sprinting)
    {
        if (!isGameOver && !isEvading)
        {
            player.setPlayerSprinting(sprinting);
        }
    }

    public void requestCursorStop()
    {
        if (!isGameOver && isEvading)
        {
            player.stopEvadeCursor();
        }
    }

    // --- getterek és setterek ---

    public Maze getMaze()
    {
        return maze;
    }

    public Player getPlayer()
    {
        return player;
    }

    public ArrayList<Enemy> getEnemies()
    {
        return enemies;
    }

    public ArrayList<Point> getCollectedKeys()
    {
        return collectedKeys;
    }

    public void setCollectedKeys(ArrayList<Point> collectedKeys)
    {
        this.collectedKeys = collectedKeys;
    }

    public boolean isExitOpen()
    {
        return exitOpen;
    }

    public void setExitOpen(boolean exitOpen)
    {
        this.exitOpen = exitOpen;
    }

    public boolean getIsGameOver()
    {
        return isGameOver;
    }

    public boolean getIsEvading()
    {
        return isEvading;
    }

    public Difficulty getCurrentDifficulty()
    {
        return currentDifficulty;
    }

    public int getStreak()
    {
        return streak;
    }

    public String getPlayerName()
    {
        return playerName;
    }

    public double getElapsedTime()
    {
        return elapsedTime;
    }

    public long getElapsedMillis()
    {
        return (long) (elapsedTime * 1000.0);
    }

    public String getFormattedPlayTime()
    {
        long totalSeconds = getElapsedMillis() / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format("%02d:%02d", minutes, seconds);
    }
}