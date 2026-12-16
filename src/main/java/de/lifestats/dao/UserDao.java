package de.lifestats.dao;

import de.lifestats.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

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

    /** Creates a new, not yet verified user. */
    public void insert(String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (email, password_hash, verified) VALUES (?, ?, FALSE)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, passwordHash);
            statement.executeUpdate();
        }
    }

    public void delete(String email) throws SQLException {
        String sql = "DELETE FROM users WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.executeUpdate();
        }
    }

    public boolean isVerified(String email) throws SQLException {
        String sql = "SELECT verified FROM users WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getBoolean("verified");
            }
        }
    }

    /** Stores a new verification code. An older code is overwritten and stops working. */
    public void saveVerificationCode(String email, String code, LocalDateTime expiresAt) throws SQLException {
        String sql = "UPDATE users SET verification_code = ?, code_expires_at = ? WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.setTimestamp(2, Timestamp.valueOf(expiresAt));
            statement.setString(3, email);
            statement.executeUpdate();
        }
    }

    /**
     * Sets verified = TRUE if the code matches and is not expired yet.
     * Returns true if that worked. The check happens in SQL, in one statement.
     */
    public boolean verify(String email, String code) throws SQLException {
        String sql = """
                UPDATE users
                SET verified = TRUE, verification_code = NULL, code_expires_at = NULL
                WHERE email = ? AND verification_code = ? AND code_expires_at > NOW()
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, code);
            return statement.executeUpdate() == 1; // 1 row changed = code was right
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
