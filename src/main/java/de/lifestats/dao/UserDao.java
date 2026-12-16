package de.lifestats.dao;

import de.lifestats.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * All SQL for the users table. Always use PreparedStatement with "?"
 * so user input can never change the SQL (SQL injection).
 */
public class UserDao {

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public void insert(String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (email, password_hash) VALUES (?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, passwordHash);
            statement.executeUpdate();
        }
    }

    /** Returns the stored Argon2 hash for this email, or null if no such user exists. */
    public String findPasswordHash(String email) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("password_hash") : null;
            }
        }
    }

    /** Returns the user with this email, or null if there is none. */
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT id, email FROM users WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new User(result.getInt("id"), result.getString("email"));
            }
        }
    }
}
