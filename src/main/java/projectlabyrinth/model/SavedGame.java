package projectlabyrinth.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public record SavedGame(
    String saveName,
    String playerName,
    Difficulty difficulty,
    int streak,
    double playTimeSeconds,
    int[][] mazeTiles,
    Point playerSpawn,
    Point exit,
    List<Point> keyPositions,
    Set<Point> collectedKeys,
    Point playerPos,
    double playerStamina,
    int playerEvadeCharges,
    List<Point> enemyPositions,
    LocalDateTime savedAt
) {}