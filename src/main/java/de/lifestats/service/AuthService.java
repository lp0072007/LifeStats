package de.lifestats.service;

import de.lifestats.dao.UserDao;
import de.lifestats.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/** Register and login logic. The controller only calls these two methods. */
public class AuthService {
    private final UserDao userDao = new UserDao();

    public void register(String email, String password) throws AuthException, SQLException {
        email = normalize(email);
        if (email.isEmpty() || password == null || password.isEmpty()) {
            throw new AuthException("Please fill in email and password.");
        }
        if (!EmailValidator.isValid(email)) {
            throw new AuthException("This is not a valid email address.");
        }
        List<String> problems = PasswordValidator.validate(password);
        if (!problems.isEmpty()) {
            throw new AuthException("Password needs:\n- " + String.join("\n- ", problems));
        }
        if (userDao.emailExists(email)) {
            throw new AuthException("This email address is already registered.");
        }
        userDao.insert(email, PasswordHasher.hash(password));
    }

    public User login(String email, String password) throws AuthException, SQLException {
        email = normalize(email);
        if (email.isEmpty() || password == null || password.isEmpty()) {
            throw new AuthException("Please fill in email and password.");
        }
        String storedHash = userDao.findPasswordHash(email);
        // Same message for "unknown email" and "wrong password",
        // so nobody can find out which emails are registered.
        if (storedHash == null || !PasswordHasher.verify(storedHash, password)) {
            throw new AuthException("Email or password is wrong.");
        }
        return userDao.findByEmail(email);
    }

    /** Trims spaces and lower-cases the email, so "Max@Mail.com " and "max@mail.com" are the same user. */
    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
