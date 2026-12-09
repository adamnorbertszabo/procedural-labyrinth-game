package projectlabyrinth.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import projectlabyrinth.model.HighScore;
import projectlabyrinth.model.HighScoreRepository;
import projectlabyrinth.model.StorageException;

public class JdbcHighScoreRepository implements HighScoreRepository
{
    //csak az első csatlakozáskor kell ellenőrizni, hogy létezik-e a tábla
    private boolean tableChecked = false;
    private final String url;
    private final String user;
    private final String password;

    //alapértelmezett konstruktor: a Database osztály adatait használja
    public JdbcHighScoreRepository()
    {
        this(Database.URL, Database.USER, Database.PASSWORD);
    }

    //tesztekhez vagy egyedi kapcsolathoz paraméterezhető konstruktor
    public JdbcHighScoreRepository(String url, String user, String password)
    {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    //kapcsolódás az adatbázishoz, első alkalommal létrehozza a highscores táblát
    private Connection connect() throws SQLException
    {
        Connection conn = DriverManager.getConnection(url, user, password);
        if (!tableChecked)
        {
            try (Statement st = conn.createStatement())
            {
                st.execute("""
                    CREATE TABLE IF NOT EXISTS highscores (
                        name       VARCHAR(50) NOT NULL,
                        streak     INTEGER     NOT NULL,
                        play_time  REAL        NOT NULL,
                        created_at TEXT        NOT NULL
                    )
                """);
            }
            tableChecked = true;
        }
        return conn;
    }

    //új eredmény beszúrása
    @Override
    public void save(HighScore score) throws StorageException
    {
        String sql = "INSERT INTO highscores (name, streak, play_time, created_at) VALUES (?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, score.name());
            ps.setInt(2, score.streak());
            ps.setDouble(3, score.playTimeSeconds());
            ps.setString(4, score.createdAt().toString());
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new StorageException("Nem sikerült elmenteni az eredményt.", e);
        }
    }

    //a top N eredmény lekérése: nagyobb streak előrébb, azonos streaknél a gyorsabb idő nyer
    @Override
    public List<HighScore> findTop(int limit) throws StorageException
    {
        String sql = """
            SELECT name, streak, play_time, created_at
            FROM highscores
            ORDER BY streak DESC, play_time ASC, created_at ASC
            LIMIT ?
        """;
        List<HighScore> list = new ArrayList<>();

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    list.add(new HighScore(
                        rs.getString("name"),
                        rs.getInt("streak"),
                        rs.getDouble("play_time"),
                        LocalDateTime.parse(rs.getString("created_at"))
                    ));
                }
            }
            return list;
        }
        catch (SQLException e)
        {
            throw new StorageException("Nem sikerült lekérni a ranglistát.", e);
        }
    }

    //összes eredmény törlése (főleg tesztekhez)
    @Override
    public void deleteAll() throws StorageException
    {
        String sql = "DELETE FROM highscores";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new StorageException("Nem sikerült törölni a ranglistát.", e);
        }
    }
}