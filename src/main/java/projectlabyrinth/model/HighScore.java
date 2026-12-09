package projectlabyrinth.model;

import java.time.LocalDateTime;

//egy elmentett eredmény az adatbázisban
public record HighScore(
    String name,
    int streak,
    double playTimeSeconds,
    LocalDateTime createdAt
) {}