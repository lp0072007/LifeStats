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
        try (Connection connection = getConnection()) {
            Statement statement = connection.createStatement();
        }
    }
}
