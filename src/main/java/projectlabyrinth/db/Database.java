package projectlabyrinth.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database
{
    public static final String URL = "jdbc:sqlite:labyrinth.db";
    public static final String USER = "";
    public static final String PASSWORD = "";

    public static Connection connect() throws SQLException
    {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}