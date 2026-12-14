package de.lifestats.dao;

import java.sql.*;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/lifestats";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void init() throws SQLException {
        // Get a connection and a Statement; both are closed automatically at the end
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            // Create the users table, but only if it doesn't exist yet
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id            INT AUTO_INCREMENT PRIMARY KEY,
                    email         VARCHAR(255) NOT NULL UNIQUE,
                    password_hash VARCHAR(255) NOT NULL,
                    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);
        }
    }
}
