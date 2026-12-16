package de.lifestats.dao;

import java.sql.*;

public class Database {
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "lifestats";
    private static final String URL = SERVER_URL + DB_NAME;
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void init() throws SQLException {
        // Step 1: connect to the MySQL server itself (no database in the URL)
        // and create the "lifestats" database if it doesn't exist yet.
        // Without this, connecting to URL fails with "Unknown database 'lifestats'".
        try (Connection connection = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }

        // Step 2: connect to the lifestats database and create the tables.
        // Connection and Statement are closed automatically at the end.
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

            // Columns for email verification. Added separately, so a users table
            // that already exists from an earlier start also gets them.
            addColumnIfMissing(connection, "users", "verified",
                    "BOOLEAN NOT NULL DEFAULT FALSE");
            addColumnIfMissing(connection, "users", "verification_code",
                    "VARCHAR(6) NULL");
            addColumnIfMissing(connection, "users", "code_expires_at",
                    "DATETIME NULL");
        }
    }

    private static void addColumnIfMissing(Connection connection, String table,
                                           String column, String definition) throws SQLException {
        // DatabaseMetaData tells us which columns a table already has
        try (ResultSet columns = connection.getMetaData()
                .getColumns(DB_NAME, null, table, column)) {
            if (columns.next()) {
                return; // column already exists
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }
}
