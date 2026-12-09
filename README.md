# Project Labyrinth

A Java Swing-based, object-oriented 2D labyrinth game featuring procedural maze generation, dynamic fog-of-war, patrolling and chasing enemies, a timed evasion mini-game, and local SQLite persistence for game saves and leaderboards.

## Features

- **Procedural Maze Generation:** Generates 2D mazes using iterative Depth-First Search (DFS) with a 4-bit wall bitmask per cell and dead-end braiding to guarantee multiple escape routes.
- **4 Difficulty Levels:** `EASY`, `MEDIUM`, `HARD`, and `IMPOSSIBLE` — dynamically scaling maze dimensions, max dead-end length, enemy count, required keys, and evade mechanics.
- **Smooth Controls & Movement:** 60 FPS interpolated grid movement with directional input buffering, instant 180° turnaround, and a stamina-based sprint mechanic.
- **Dynamic Fog-of-War:** Visibility is restricted to a 3-tile radius around the player, narrowing down to a forward line-of-sight cone when exhausted.
- **Enemy AI & Evade Mini-Game:** Enemies patrol randomly and chase the player within a 4-tile line of sight (tracking the last known position and direction). On collision, players with remaining evade charges trigger a timed cursor mini-game to swap positions and stun the enemy for 1.5 seconds.
- **Save/Load & Leaderboard:** Full game state serialization (including the 2D maze grid and entity positions) and a Top 10 leaderboard stored locally in SQLite.

## Controls

| Key | Action |
| :--- | :--- |
| `W` `A` `S` `D` / `Arrow Keys` | Move (with input buffering) |
| `Shift` | Sprint (consumes stamina) |
| `Space` | Stop cursor during Evade mini-game |
| `P` / `ESC` | Pause / Resume |
| `Ctrl + N` | New Game |
| `Ctrl + S` / `Ctrl + L` | Save / Load Game |
| `Ctrl + H` | View Top 10 High Scores |
| `Ctrl + M` | Return to Main Menu |

## Architecture

The project follows a clean, three-layer architecture with strict unidirectional dependencies:

- **`projectlabyrinth.view` (Frontend):** Swing UI (`CardLayout`), 64×64 pixel-art sprite rendering (with primitive graphic fallbacks), HUD, Fog-of-War rendering (`java.awt.geom.Area`), and the 60 FPS `GameLoop`. Contains no game rules or SQL logic.
- **`projectlabyrinth.model` (Backend):** Pure Java domain logic with zero Swing, AWT, or SQL dependencies. Includes `MazeGenerator`, `MazePopulator` (centroid & BFS-based placement), `GraphUtils`, `Player`, `Enemy`, `Evade`, `Leaderboard`, `SaveManager`, Repository interfaces, and DTOs.
- **`projectlabyrinth.db` (Persistence):** SQLite JDBC implementation (`JdbcHighScoreRepository`, `JdbcSaveRepository`) using code-first table creation, `PreparedStatement` queries for SQL injection protection, and custom serialization for 2D grids.

## Tech Stack

- **Language:** Java (JDK)
- **GUI:** Java Swing / AWT
- **Database:** SQLite (`sqlite-jdbc 3.49.1.0`)
- **Build & Testing:** Maven, JUnit 4

## Getting Started

No external database server is required — `labyrinth.db` is created automatically in the project directory on the first save or leaderboard query.

### Prerequisites
- Java JDK
- Apache Maven

### Run the Game
```bash
mvn compile exec:java
```

### Run the Tests
The project includes **27 automated JUnit 4 tests** across 5 test classes (`MazeGeneratorTest`, `GameModelTest`, `LeaderboardTest`, `JdbcHighscoreRepositoryTest`, `JdbcSaveRepositoryTest`). Tests run headless using in-memory repositories and temporary SQLite databases.

```bash
mvn test
```

## Author

**Szabó Ádám Norbert** — Computer Science (PTI) BSc Student, ELTE IK
