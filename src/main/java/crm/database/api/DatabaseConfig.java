package crm.database.api;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String URL = "jdbc:postgresql://localhost:5432/crm_electronics";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1111";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver не знайдено!", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}