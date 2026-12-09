package projectlabyrinth.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import org.junit.Test;

/**
 * A GameModel tesztjei Swing és adatbázis nélkül.
 */
public class GameModelTest {

    // Ellenőrzi egy új játék induló állapotát: név, nehézség, 0 streak és idő,
    // nincs game over/pause, létrejött a pálya és a játékos, és a spawn nem teljesen zárt/falon van.
    @Test
    public void newGameInitializesStateAndValidSpawn() {
        GameModel model = new GameModel("Péter", Difficulty.EASY);

        assertEquals("Péter", model.getPlayerName());
        assertEquals(Difficulty.EASY, model.getCurrentDifficulty());
        assertEquals(0, model.getStreak());
        assertEquals(0.0, model.getElapsedTime(), 0.0001);
        assertFalse(model.getIsGameOver());
        assertFalse(model.isPaused());
        assertNotNull(model.getMaze());
        assertNotNull(model.getPlayer());

        Point spawn = model.getMaze().getPlayerSpawn();
        assertNotNull(spawn);
        assertEquals(spawn, model.getPlayer().getPosition());
        // A bitmaszkban a 15 (1+2+4+8) jelenti, hogy minden irány zárt; érvényes mezőn van legalább egy nyitás.
        assertTrue(model.getMaze().getMazeTileValue(spawn) < 15);
    }

    // Ellenőrzi, hogy az elapsedTime futás közben nő az update(deltaTime) hatására,
    // pause állapotban viszont megáll, majd feloldás után tovább számol.
    @Test
    public void updateAdvancesTimeWhenRunningAndStopsWhenPaused() {
        GameModel model = new GameModel("Péter", Difficulty.EASY);

        model.update(0.5);
        assertEquals(0.5, model.getElapsedTime(), 0.0001);

        model.togglePause();
        assertTrue(model.isPaused());
        model.update(1.0);
        assertEquals(0.5, model.getElapsedTime(), 0.0001);

        model.togglePause();
        assertFalse(model.isPaused());
        model.update(0.25);
        assertEquals(0.75, model.getElapsedTime(), 0.0001);
    }

    // Ellenőrzi, hogy pálya teljesítésekor (gameWon) eggyel nő a streak,
    // kiürülnek az összegyűjtött kulcsok, bezáródik a kijárat, és új pályára/spawnra kerül a játékos.
    @Test
    public void gameWonIncrementsStreakAndResetsKeysAndExit() {
        GameModel model = new GameModel("Péter", Difficulty.MEDIUM);
        model.setCollectedKeys(new ArrayList<>(model.getMaze().getKeyPositions()));
        model.setExitOpen(true);

        model.gameWon();

        assertEquals(1, model.getStreak());
        assertTrue(model.getCollectedKeys().isEmpty());
        assertFalse(model.isExitOpen());
        assertEquals(model.getMaze().getPlayerSpawn(), model.getPlayer().getPosition());
    }

    // Ellenőrzi, hogy gameLost() hatására isGameOver igazra vált, és a későbbi update() hívások
    // már nem növelik tovább az eltelt időt.
    @Test
    public void gameLostSetsGameOverAndStopsUpdates() {
        GameModel model = new GameModel("Péter", Difficulty.EASY);
        model.update(2.0);

        model.gameLost();

        assertTrue(model.getIsGameOver());
        model.update(5.0);
        assertEquals(2.0, model.getElapsedTime(), 0.0001);
    }

    // Ellenőrzi a teljes mentés -> visszatöltés körfolyamatot (toSavedGame -> new GameModel(saved)):
    // megmarad a játékosnév, nehézség, streak, eltelt idő, pozíció, stamina és az enemyk száma.
    @Test
    public void roundTripThroughSavedGamePreservesProgress() {
        GameModel original = new GameModel("Anna", Difficulty.HARD);
        original.update(12.5);
        original.gameWon();
        original.update(3.5);
        original.getPlayer().setStamina(85.0);

        SavedGame saved = original.toSavedGame("mentes1");
        GameModel restored = new GameModel(saved);

        assertEquals("Anna", restored.getPlayerName());
        assertEquals(Difficulty.HARD, restored.getCurrentDifficulty());
        assertEquals(1, restored.getStreak());
        assertEquals(16.0, restored.getElapsedTime(), 0.0001);
        assertEquals(original.getPlayer().getPosition(), restored.getPlayer().getPosition());
        assertEquals(85.0, restored.getPlayer().getStamina(), 0.0001);
        assertEquals(original.getEnemies().size(), restored.getEnemies().size());
    }
}