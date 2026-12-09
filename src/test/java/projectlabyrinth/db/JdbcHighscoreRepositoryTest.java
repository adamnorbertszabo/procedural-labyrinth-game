package projectlabyrinth.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import projectlabyrinth.model.HighScore;
import projectlabyrinth.model.StorageException;

/**
 * A JdbcHighScoreRepository tesztjei ideiglenes SQLite-fájlon.
 */
public class JdbcHighscoreRepositoryTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 7, 15, 35, 0);

    private Path tempDbFile;
    private JdbcHighScoreRepository repository;

    @Before
    public void setUp() throws IOException {
        tempDbFile = Files.createTempFile("labyrinth-hs-test", ".db");
        repository = new JdbcHighScoreRepository("jdbc:sqlite:" + tempDbFile, "", "");
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempDbFile);
    }

    // Ellenőrzi az üres (code-first által frissen létrehozott) táblából a lekérdezést: üres listát ad vissza.
    @Test
    public void emptyDatabaseReturnsEmptyList() throws StorageException {
        assertTrue(repository.findTop(10).isEmpty());
    }

    // Ellenőrzi, hogy egy elmentett HighScore rekord pontosan ugyanazokkal az értékekkel olvasható vissza.
    @Test
    public void savedScoreIsReadBack() throws StorageException {
        HighScore hs = new HighScore("Anna", 3, 48.5, T0);
        repository.save(hs);

        List<HighScore> top = repository.findTop(10);
        assertEquals(1, top.size());
        assertEquals(hs, top.get(0));
    }

    // Ellenőrzi az SQL ORDER BY logikát: előbb streak csökkenőben, holtverseny esetén play_time növekvőben.
    @Test
    public void topOrdersByStreakDescThenPlayTimeAsc() throws StorageException {
        repository.save(new HighScore("SlowLeader", 4, 120.0, T0));
        repository.save(new HighScore("FastLeader", 4, 55.0, T0.plusMinutes(1)));
        repository.save(new HighScore("LowerStreak", 2, 10.0, T0.plusMinutes(2)));

        List<HighScore> top = repository.findTop(10);
        assertEquals("FastLeader", top.get(0).name());
        assertEquals("SlowLeader", top.get(1).name());
        assertEquals("LowerStreak", top.get(2).name());
    }

    // Ellenőrzi, hogy a PreparedStatement paraméterezés miatt a névbe írt SQL-kód nem fut le,
    // hanem sima szövegként mentődik el.
    @Test
    public void sqlInjectionInNameIsStoredAsPlainText() throws StorageException {
        String evilName = "Robert'); DROP TABLE highscores; --";
        repository.save(new HighScore(evilName, 1, 20.0, T0));

        List<HighScore> top = repository.findTop(10);
        assertEquals(1, top.size());
        assertEquals(evilName, top.get(0).name());
    }

    // Ellenőrzi, hogy a deleteAll() kitörli az összes sort a highscores táblából.
    @Test
    public void deleteAllEmptiesTable() throws StorageException {
        repository.save(new HighScore("Anna", 2, 30.0, T0));
        repository.deleteAll();

        assertTrue(repository.findTop(10).isEmpty());
    }
}