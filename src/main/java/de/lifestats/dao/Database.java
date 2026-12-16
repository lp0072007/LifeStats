package de.lifestats.dao;

import java.sql.*;

/**
 * Everything about the database connection lives here.
 *
 * We use MySQL from XAMPP and talk to it with JDBC (package java.sql,
 * built into Java). The MySQL driver comes from Maven (mysql-connector-j).
 *
 * Rules for the rest of the program:
 *  - Call init() once at startup: it creates the database and tables if they are missing.
 *  - Whenever you need the database, call getConnection() inside try-with-resources,
 *    so the connection is closed again automatically.
 *  - For SQL with values from the user, always use a PreparedStatement
 *    with ? placeholders (protects against SQL injection).
 */
public class Database {
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "lifestats";
    private static final String URL = SERVER_URL + DB_NAME;
    private static final String USER = "root";
    private static final String PASSWORD = "";

    /**
     * Opens a NEW connection every time it is called.
     * There is no shared static connection, so every thread
     * (e.g. the UI thread and a background task) works with its own connection.
     * The caller must close it, best with try-with-resources:
     *   try (Connection c = Database.getConnection()) { ... }
     */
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
        // A plain Statement is fine here because this SQL is fixed text with no user input.
        // The order matters: users first, then variables, then entries,
        // because each table points to the one before it.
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

            // Create the variables table: things a user tracks, e.g. "Sleep" or "Steps".
            // user_id points to users.id (foreign key). If a user is deleted,
            // their variables are deleted too (ON DELETE CASCADE).
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS variables (
                    id      INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT          NOT NULL,
                    name    VARCHAR(100) NOT NULL,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                )
                """);

            // Create the entries table: one value of a variable on one day.
            // UNIQUE (variable_id, date) means: only one value per variable and day.
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS entries (
                    id          INT AUTO_INCREMENT PRIMARY KEY,
                    variable_id INT    NOT NULL,
                    date        DATE   NOT NULL,
                    value       DOUBLE NOT NULL,
                    UNIQUE (variable_id, date),
                    FOREIGN KEY (variable_id) REFERENCES variables(id) ON DELETE CASCADE
                )
                """);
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
