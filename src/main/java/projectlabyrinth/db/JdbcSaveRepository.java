package projectlabyrinth.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import projectlabyrinth.model.Difficulty;
import projectlabyrinth.model.Point;
import projectlabyrinth.model.SaveRepository;
import projectlabyrinth.model.SavedGame;
import projectlabyrinth.model.StorageException;

public class JdbcSaveRepository implements SaveRepository
{
    //csak az első csatlakozáskor kell ellenőrizni, hogy létezik-e a tábla
    private boolean tableChecked = false;
    private final String url;
    private final String user;
    private final String password;

    //alapértelmezett konstruktor: a Database osztály adatait használja
    public JdbcSaveRepository()
    {
        this(Database.URL, Database.USER, Database.PASSWORD);
    }

    //tesztekhez vagy egyedi kapcsolatához paraméterezhető konstruktor
    public JdbcSaveRepository(String url, String user, String password)
    {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    //kapcsolódás az adatbázishoz, első alkalommal létrehozza a saved_games táblát
    private Connection connect() throws SQLException
    {
        Connection conn = DriverManager.getConnection(url, user, password);
        if (!tableChecked)
        {
            try (Statement st = conn.createStatement())
            {
                st.execute("""
                    CREATE TABLE IF NOT EXISTS saved_games (
                        save_name       TEXT PRIMARY KEY,
                        player_name     TEXT NOT NULL,
                        difficulty      TEXT NOT NULL,
                        streak          INTEGER NOT NULL,
                        play_time       REAL NOT NULL,
                        maze_tiles      TEXT NOT NULL,
                        player_spawn    TEXT NOT NULL,
                        exit_pos        TEXT NOT NULL,
                        key_positions   TEXT NOT NULL,
                        collected_keys  TEXT NOT NULL,
                        player_pos      TEXT NOT NULL,
                        player_stamina  REAL NOT NULL,
                        evade_charges   INTEGER NOT NULL,
                        enemy_positions TEXT NOT NULL,
                        saved_at        TEXT NOT NULL
                    )
                """);
            }
            tableChecked = true;
        }
        return conn;
    }

    //játékállás mentése (ha már van ilyen nevű mentés, felülírja)
    @Override
    public void save(SavedGame g) throws StorageException
    {
        String sql = """
            INSERT OR REPLACE INTO saved_games
            (save_name, player_name, difficulty, streak, play_time, maze_tiles,
             player_spawn, exit_pos, key_positions, collected_keys,
             player_pos, player_stamina, evade_charges, enemy_positions, saved_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            //a ?-ek helyére bekötjük az adatokat (sql injection ellen)
            ps.setString(1, g.saveName().trim());
            ps.setString(2, g.playerName());
            ps.setString(3, g.difficulty().name());
            ps.setInt(4, g.streak());
            ps.setDouble(5, g.playTimeSeconds());
            ps.setString(6, serializeTiles(g.mazeTiles()));
            ps.setString(7, serializePoint(g.playerSpawn()));
            ps.setString(8, serializePoint(g.exit()));
            ps.setString(9, serializePoints(g.keyPositions()));
            ps.setString(10, serializePoints(g.collectedKeys()));
            ps.setString(11, serializePoint(g.playerPos()));
            ps.setDouble(12, g.playerStamina());
            ps.setInt(13, g.playerEvadeCharges());
            ps.setString(14, serializePoints(g.enemyPositions()));
            ps.setString(15, g.savedAt().toString());
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new StorageException("Nem sikerült elmenteni a játékot.", e);
        }
    }

    //mentés visszatöltése név alapján; ha nincs ilyen, null-t ad vissza
    @Override
    public SavedGame load(String saveName) throws StorageException
    {
        String sql = "SELECT * FROM saved_games WHERE save_name = ?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, saveName);
            try (ResultSet rs = ps.executeQuery())
            {
                if (!rs.next())
                {
                    return null;
                }
                //visszaalakítjuk a szöveges oszlopokat a játék saját típusaiba
                return new SavedGame(
                    rs.getString("save_name"),
                    rs.getString("player_name"),
                    Difficulty.valueOf(rs.getString("difficulty")),
                    rs.getInt("streak"),
                    rs.getDouble("play_time"),
                    deserializeTiles(rs.getString("maze_tiles")),
                    deserializePoint(rs.getString("player_spawn")),
                    deserializePoint(rs.getString("exit_pos")),
                    deserializePointList(rs.getString("key_positions")),
                    new HashSet<>(deserializePointList(rs.getString("collected_keys"))),
                    deserializePoint(rs.getString("player_pos")),
                    rs.getDouble("player_stamina"),
                    rs.getInt("evade_charges"),
                    deserializePointList(rs.getString("enemy_positions")),
                    LocalDateTime.parse(rs.getString("saved_at"))
                );
            }
        }
        catch (SQLException e)
        {
            throw new StorageException("Nem sikerült betölteni a mentést.", e);
        }
    }

    //az összes mentés neve, legfrissebbel elöl
    @Override
    public List<String> listSaveNames() throws StorageException
    {
        String sql = "SELECT save_name FROM saved_games ORDER BY saved_at DESC";
        List<String> names = new ArrayList<>();

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                names.add(rs.getString("save_name"));
            }
            return names;
        }
        catch (SQLException e)
        {
            throw new StorageException("Nem sikerült listázni a mentéseket.", e);
        }
    }

    //egy mentés törlése név alapján
    @Override
    public void delete(String saveName) throws StorageException
    {
        String sql = "DELETE FROM saved_games WHERE save_name = ?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, saveName);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new StorageException("Nem sikerült törölni a mentést.", e);
        }
    }

    //egy pontot "x:y" szöveggé alakít
    private String serializePoint(Point p)
    {
        return p.x() + ":" + p.y();
    }

    //visszaalakítja az "x:y" szöveget Point-tá
    private Point deserializePoint(String s)
    {
        String[] parts = s.split(":");
        return new Point(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }

    //több pontot pontosvesszővel elválasztott szöveggé fűz össze ("x1:y1;x2:y2")
    private String serializePoints(Iterable<Point> points)
    {
        StringBuilder sb = new StringBuilder();
        for (Point p : points)
        {
            if (sb.length() > 0) sb.append(";");
            sb.append(serializePoint(p));
        }
        return sb.toString();
    }

    //visszaalakítja a pontosvesszővel elválasztott pontokat listává
    private List<Point> deserializePointList(String s)
    {
        List<Point> list = new ArrayList<>();
        if (s == null || s.isEmpty()) return list;
        for (String token : s.split(";"))
        {
            list.add(deserializePoint(token));
        }
        return list;
    }

    //a 2D-s pályát "szélességxmagasság|v1,v2,..." formátumú szöveggé alakítja
    private String serializeTiles(int[][] tiles)
    {
        int cols = tiles.length;
        int rows = tiles[0].length;
        StringBuilder sb = new StringBuilder();
        sb.append(cols).append("x").append(rows).append("|");
        for (int x = 0; x < cols; x++)
        {
            for (int y = 0; y < rows; y++)
            {
                if (x > 0 || y > 0) sb.append(",");
                sb.append(tiles[x][y]);
            }
        }
        return sb.toString();
    }

    //visszaépíti a 2D-s pálya tömböt a szövegből
    private int[][] deserializeTiles(String s)
    {
        String[] main = s.split("\\|");
        String[] dims = main[0].split("x");
        int cols = Integer.parseInt(dims[0]);
        int rows = Integer.parseInt(dims[1]);
        String[] vals = main[1].split(",");

        int[][] tiles = new int[cols][rows];
        int idx = 0;
        for (int x = 0; x < cols; x++)
        {
            for (int y = 0; y < rows; y++)
            {
                tiles[x][y] = Integer.parseInt(vals[idx++]);
            }
        }
        return tiles;
    }
}