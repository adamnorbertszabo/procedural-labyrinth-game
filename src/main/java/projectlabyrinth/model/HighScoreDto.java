package projectlabyrinth.model;

import java.time.LocalDateTime;

//a nézetnek szánt adatobjektum, már a kiszámolt helyezéssel
public record HighScoreDto(
    int rank,
    String name,
    int streak,
    double playTimeSeconds,
    LocalDateTime createdAt
) {}