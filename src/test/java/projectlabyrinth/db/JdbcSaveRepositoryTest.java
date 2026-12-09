package projectlabyrinth.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import projectlabyrinth.model.Difficulty;
import projectlabyrinth.model.GameModel;
import projectlabyrinth.model.SavedGame;
import projectlabyrinth.model.StorageException;

/**
 * A JdbcSaveRepository tesztjei ideiglenes SQLite-fájlon.
 */
public class JdbcSaveRepositoryTest {

    private Path tempDbFile;
    private JdbcSaveRepository repository;

    @Before
    public void setUp() throws IOException {
        tempDbFile = Files.createTempFile("labyrinth-save-test", ".db");
        repository = new JdbcSaveRepository("jdbc:sqlite:" + tempDbFile, "", "");
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempDbFile);
    }

    // Végigteszteli a mentés teljes életciklusát: üres állapot és nem létező mentés (null),
    // mentés, névlistázás, visszatöltés és a főbb adatok egyezése, végül törlés.
    @Test
    public void saveLoadListAndDeleteWorkEndToEnd() throws StorageException {
        assertTrue(repository.listSaveNames().isEmpty());
        assertNull(repository.load("nincs-ilyen"));

        GameModel model = new GameModel("Béla", Difficulty.MEDIUM);
        model.update(25.0);
        SavedGame toSave = model.toSavedGame("proba-mentes");

        repository.save(toSave);

        List<String> names = repository.listSaveNames();
        assertEquals(1, names.size());
        assertEquals("proba-mentes", names.get(0));

        SavedGame loaded = repository.load("proba-mentes");
        assertNotNull(loaded);
        assertEquals("Béla", loaded.playerName());
        assertEquals(Difficulty.MEDIUM, loaded.difficulty());
        assertEquals(25.0, loaded.playTimeSeconds(), 0.0001);
        assertEquals(toSave.playerPos(), loaded.playerPos());
        assertEquals(toSave.mazeTiles().length, loaded.mazeTiles().length);

        repository.delete("proba-mentes");
        assertNull(repository.load("proba-mentes"));
    }
}