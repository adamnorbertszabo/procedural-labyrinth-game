package projectlabyrinth.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Leaderboard
{
    public static final int MAX_NAME_LENGTH = 50;

    private final HighScoreRepository repository;

    public Leaderboard(HighScoreRepository repository)
    {
        this.repository = repository;
    }

    //név ellenőrzése és eredmény mentése az aktuális időponttal
    public void save(String name, int streak, double playTimeSeconds) throws StorageException
    {
        if (!isValidName(name))
        {
            throw new IllegalArgumentException("A név 1 és " + MAX_NAME_LENGTH + " karakter között lehet!");
        }
        HighScore score = new HighScore(name.trim(), streak, playTimeSeconds, LocalDateTime.now());
        repository.save(score);
    }

    //a legjobb limit eredmény lekérése, már DTO-ként (helyezéssel ellátva)
    public List<HighScoreDto> top(int limit) throws StorageException
    {
        if (limit <= 0)
        {
            throw new IllegalArgumentException("A limitnek pozitívnak kell lennie!");
        }
        List<HighScore> scores = repository.findTop(limit);
        List<HighScoreDto> result = new ArrayList<>();
        for (int i = 0; i < scores.size(); i++)
        {
            result.add(toDto(i + 1, scores.get(i)));
        }
        return result;
    }

    //modell -> DTO átalakítás
    static HighScoreDto toDto(int rank, HighScore score)
    {
        return new HighScoreDto(rank, score.name(), score.streak(), score.playTimeSeconds(), score.createdAt());
    }

    //ellenőrzi, hogy nem üres-e és nem túl hosszú-e a név
    public static boolean isValidName(String name)
    {
        if (name == null)
        {
            return false;
        }
        String trimmed = name.trim();
        return !trimmed.isEmpty() && trimmed.length() <= MAX_NAME_LENGTH;
    }
    
    //összes eredmény törlése a ranglistából
    public void clear() throws StorageException
    {
        repository.deleteAll();
    }
}