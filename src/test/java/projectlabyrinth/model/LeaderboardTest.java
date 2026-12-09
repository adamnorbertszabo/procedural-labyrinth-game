package projectlabyrinth.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.Test;

/**
 * A Leaderboard backend tesztjei ADATBÁZIS NÉLKÜL, memóriabeli tárolóval.
 */
public class LeaderboardTest {

    // Teszt-tároló memóriában, hogy ne kelljen hozzá SQLite.
    private static class InMemoryRepository implements HighScoreRepository {

        private final List<HighScore> scores = new ArrayList<>();

        @Override
        public void save(HighScore highScore) {
            scores.add(highScore);
        }

        @Override
        public List<HighScore> findTop(int limit) {
            return scores.stream()
                    .sorted(Comparator.comparingInt(HighScore::streak).reversed()
                            .thenComparingDouble(HighScore::playTimeSeconds)
                            .thenComparing(HighScore::createdAt))
                    .limit(limit)
                    .toList();
        }

        @Override
        public void deleteAll() {
            scores.clear();
        }
    }

    private final InMemoryRepository repository = new InMemoryRepository();
    private final Leaderboard leaderboard = new Leaderboard(repository);

    // Ellenőrzi, hogy mentéskor levágja a név szélein lévő szóközöket, elmenti a streaket és időt,
    // és az aktuális időbélyeget (createdAt) rendeli a rekordhoz.
    @Test
    public void saveTrimsNameAndSetsCurrentTime() throws StorageException {
        LocalDateTime before = LocalDateTime.now().withNano(0);

        leaderboard.save("  Anna  ", 3, 45.5);

        assertEquals(1, repository.scores.size());
        HighScore saved = repository.scores.get(0);
        assertEquals("Anna", saved.name());
        assertEquals(3, saved.streak());
        assertEquals(45.5, saved.playTimeSeconds(), 0.0001);
        assertFalse(saved.createdAt().isBefore(before));
    }

    // Ellenőrzi, hogy a top() a legjobbal kezdi: nagyobb streak előrébb kerül,
    // azonos streaknél pedig a kisebb (gyorsabb) playTimeSeconds nyer, és sorszámozza (rank) a DTO-kat.
    @Test
    public void topOrdersByStreakDescThenFasterTimeAsc() throws StorageException {
        leaderboard.save("Bence", 2, 30.0);
        leaderboard.save("Csilla", 5, 90.0);
        leaderboard.save("David", 5, 40.0);

        List<HighScoreDto> top = leaderboard.top(3);

        assertEquals(3, top.size());
        assertEquals(1, top.get(0).rank());
        assertEquals("David", top.get(0).name());
        assertEquals(2, top.get(1).rank());
        assertEquals("Csilla", top.get(1).name());
        assertEquals(3, top.get(2).rank());
        assertEquals("Bence", top.get(2).name());
    }

    // Ellenőrzi, hogy a toDto() segédmetódus a HighScore modell mezői mellé helyesen
    // beilleszti a megadott helyezést (rank) egy HighScoreDto példányba.
    @Test
    public void toDtoCopiesModelAndAddsRank() {
        LocalDateTime t = LocalDateTime.of(2026, 12, 7, 15, 35, 0);

        HighScoreDto dto = Leaderboard.toDto(2, new HighScore("Emma", 4, 62.0, t));

        assertEquals(new HighScoreDto(2, "Emma", 4, 62.0, t), dto);
    }

    // Ellenőrzi, hogy üres ranglista esetén a top() üres listát ad vissza hiba nélkül.
    @Test
    public void emptyLeaderboardGivesEmptyList() throws StorageException {
        assertTrue(leaderboard.top(10).isEmpty());
    }

    // Ellenőrzi, hogy csupa szóközből álló névre a save() IllegalArgumentException kivételt dob.
    @Test(expected = IllegalArgumentException.class)
    public void blankNameIsRejected() throws StorageException {
        leaderboard.save("   ", 1, 10.0);
    }

    // Ellenőrzi, hogy null névre a save() IllegalArgumentException kivételt dob.
    @Test(expected = IllegalArgumentException.class)
    public void nullNameIsRejected() throws StorageException {
        leaderboard.save(null, 1, 10.0);
    }

    // Ellenőrzi, hogy a MAX_NAME_LENGTH-nél hosszabb névre a save() IllegalArgumentException kivételt dob.
    @Test(expected = IllegalArgumentException.class)
    public void tooLongNameIsRejected() throws StorageException {
        leaderboard.save("a".repeat(Leaderboard.MAX_NAME_LENGTH + 1), 1, 10.0);
    }

    // Ellenőrzi, hogy 0 (vagy negatív) limit értékre a top() IllegalArgumentException kivételt dob.
    @Test(expected = IllegalArgumentException.class)
    public void nonPositiveLimitIsRejected() throws StorageException {
        leaderboard.top(0);
    }

    // Ellenőrzi, hogy a clear() hívása törli a ranglista elemeit a tárolóból.
    @Test
    public void clearEmptiesLeaderboard() throws StorageException {
        leaderboard.save("Anna", 1, 12.0);
        leaderboard.clear();

        assertTrue(leaderboard.top(10).isEmpty());
    }

    // Ellenőrzi, hogy ha a névvalidáció elutasít egy mentést, a hibás adat nem kerül be a repositoryba.
    @Test
    public void rejectedNamesAreNotStored() {
        try {
            leaderboard.save("", 1, 10.0);
        } catch (IllegalArgumentException | StorageException ignored) {
        }

        assertTrue(repository.scores.isEmpty());
    }

    // Ellenőrzi az isValidName() szabályait különböző érvényes és érvénytelen bemenetekre
    // (null, üres, szóközök, pontosan maximális hossz, túl hosszú).
    @Test
    public void isValidNameChecksBlankAndLength() {
        assertTrue(Leaderboard.isValidName("Anna"));
        assertTrue(Leaderboard.isValidName("  Anna  "));
        assertTrue(Leaderboard.isValidName("a".repeat(Leaderboard.MAX_NAME_LENGTH)));
        assertFalse(Leaderboard.isValidName(null));
        assertFalse(Leaderboard.isValidName(""));
        assertFalse(Leaderboard.isValidName("   "));
        assertFalse(Leaderboard.isValidName("a".repeat(Leaderboard.MAX_NAME_LENGTH + 1)));
    }
}