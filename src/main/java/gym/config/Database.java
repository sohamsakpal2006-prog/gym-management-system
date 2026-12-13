
package gym.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL =
            System.getenv().getOrDefault(
                    "GYM_DB_URL",
                    "jdbc:mysql://localhost:3306/gym_management_new?useSSL=false&serverTimezone=UTC"
            );

    private static final String USER =
            System.getenv().getOrDefault("GYM_DB_USER", "root");

    private static final String PASSWORD =
            System.getenv().getOrDefault("GYM_DB_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() throws SQLException {
        try (Connection con = getConnection()) {
            System.out.println("MySQL connected successfully!");
        }
    }
}
