package projectlabyrinth.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import org.junit.Test;

/**
 * A procedurális pályagenerálás (MazeGenerator és MazePopulator) JUnit tesztjei.
 */
public class MazeGeneratorTest {

    // Ellenőrzi, hogy a generált 2D-s pálya tömb mérete pontosan megegyezik a kiválasztott
    // Difficulty (nehézségi szint) szélességével és magasságával minden nehézségen.
    @Test
    public void generatedMazeMatchesDifficultyDimensions() {
        for (Difficulty diff : Difficulty.values()) {
            Maze maze = new Maze();
            new MazeGenerator(diff, maze);

            int[][] tiles = maze.getMazeTiles();
            assertNotNull(tiles);
            assertEquals(diff.getWidth(), tiles.length);
            assertEquals(diff.getHeight(), tiles[0].length);
        }
    }

    // Ellenőrzi, hogy minden mező bitmaszkja érvényes (0 és 15 között), és a szomszédos
    // mezők közötti falak szimmetrikusak (ha az egyik irányban nyitott, a szomszédban is az).
    @Test
    public void wallsAreValidAndSymmetricBetweenNeighbours() {
        Maze maze = new Maze();
        new MazeGenerator(Difficulty.MEDIUM, maze);
        int[][] tiles = maze.getMazeTiles();
        int cols = tiles.length;
        int rows = tiles[0].length;

        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                int val = tiles[x][y];
                assertTrue(val >= 0 && val <= 15);

                for (Direction dir : Direction.values()) {
                    int nx = x + dir.getDx();
                    int ny = y + dir.getDy();
                    if (nx >= 0 && nx < cols && ny >= 0 && ny < rows) {
                        boolean openFromCurrent = (val & dir.getWallBit()) == 0;
                        boolean openFromNeighbour = (tiles[nx][ny] & dir.opposite().getWallBit()) == 0;
                        assertEquals(openFromCurrent, openFromNeighbour);
                    }
                }
            }
        }
    }

    // Ellenőrzi szélességi bejárással (BFS), hogy a pálya minden mezője elérhető a (0, 0) pontból
    // (nem keletkeznek elzárt, megközelíthetetlen szigetek).
    @Test
    public void allTilesAreReachableFromOrigin() {
        Maze maze = new Maze();
        new MazeGenerator(Difficulty.EASY, maze);
        int[][] tiles = maze.getMazeTiles();
        int cols = tiles.length;
        int rows = tiles[0].length;

        Point start = new Point(0, 0);
        Set<Point> visited = new HashSet<>();
        Queue<Point> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            Point curr = queue.poll();
            int val = tiles[curr.x()][curr.y()];
            for (Direction dir : Direction.values()) {
                if ((val & dir.getWallBit()) == 0) {
                    Point next = GraphUtils.getNextPointInDir(curr, dir);
                    if (next.x() >= 0 && next.x() < cols && next.y() >= 0 && next.y() < rows
                            && visited.add(next)) {
                        queue.add(next);
                    }
                }
            }
        }

        assertEquals(cols * rows, visited.size());
    }

    // Ellenőrzi, hogy a pálya belső/külső szélein nem "lóg ki" nyitott járat a pálya határán túlra.
    @Test
    public void outerBorderDoesNotOpenOutsideBounds() {
        Maze maze = new Maze();
        new MazeGenerator(Difficulty.EASY, maze);
        int[][] tiles = maze.getMazeTiles();
        int cols = tiles.length;
        int rows = tiles[0].length;

        for (int x = 0; x < cols; x++) {
            assertTrue((tiles[x][0] & Direction.NORTH.getWallBit()) != 0);
            assertTrue((tiles[x][rows - 1] & Direction.SOUTH.getWallBit()) != 0);
        }
        for (int y = 0; y < rows; y++) {
            assertTrue((tiles[0][y] & Direction.WEST.getWallBit()) != 0);
            assertTrue((tiles[cols - 1][y] & Direction.EAST.getWallBit()) != 0);
        }
    }

    // Ellenőrzi a MazePopulator működését: létezik playerSpawn és exit, és a kulcsok száma
    // legfeljebb annyi, amennyit az adott nehézség előír.
    @Test
    public void populatorPlacesSpawnExitAndKeys() {
        Maze maze = new Maze();
        new MazeGenerator(Difficulty.MEDIUM, maze);
        new MazePopulator(Difficulty.MEDIUM, maze);

        assertNotNull(maze.getPlayerSpawn());
        assertNotNull(maze.getExit());
        assertFalse(maze.getPlayerSpawn().equals(maze.getExit()));
        assertTrue(maze.getKeyPositions().size() <= Difficulty.MEDIUM.getKeys());
    }
}