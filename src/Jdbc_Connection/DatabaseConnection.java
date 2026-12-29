package Jdbc_Connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens connections with the settings from DB_URL, DB_USER and DB_PASSWORD. */
public final class DatabaseConnection {

    private static final String URL = setting("DB_URL", "jdbc:mysql://localhost:3306/silly_skies");
    private static final String USER = setting("DB_USER", "silly_skies");
    private static final String PASSWORD = setting("DB_PASSWORD", "");

    private DatabaseConnection() {
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    /** Returns a new connection. The caller closes it. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
