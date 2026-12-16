package de.lifestats.service;

import de.lifestats.dao.UserDao;
import de.lifestats.model.User;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Register, verify and login logic. The controllers only call these methods. */
public class AuthService {
    public static final int CODE_VALID_MINUTES = 15;

    private final UserDao userDao = new UserDao();
    private final MailService mailService = new MailService();
    // SecureRandom instead of Random: its numbers can't be predicted
    private final SecureRandom random = new SecureRandom();

    /** Creates the (not yet verified) account and emails a 6-digit code. */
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
        try {
            sendNewCode(email);
        } catch (AuthException e) {
            // Mail could not be sent: remove the account again,
            // so the user can simply try to register once more.
            userDao.delete(email);
            throw e;
        }
    }

    /** Creates a new code, saves it and emails it. Any older code stops working. */
    public void sendNewCode(String email) throws AuthException, SQLException {
        email = normalize(email);
        String code = String.format("%06d", random.nextInt(1_000_000)); // 000000 - 999999
        userDao.saveVerificationCode(email, code, LocalDateTime.now().plusMinutes(CODE_VALID_MINUTES));
        try {
            mailService.sendVerificationCode(email, code);
        } catch (Exception e) {
            e.printStackTrace();
            throw new AuthException("Could not send the email: " + e.getMessage());
        }
    }

    public void verify(String email, String code) throws AuthException, SQLException {
        email = normalize(email);
        code = code == null ? "" : code.trim();
        if (code.isEmpty()) {
            throw new AuthException("Please enter the code from the email.");
        }
        if (!userDao.verify(email, code)) {
            throw new AuthException("The code is wrong or expired. Click \"Send new code\" to get a new one.");
        }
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
        if (!userDao.isVerified(email)) {
            throw new NotVerifiedException("Please verify your email address first.");
        }
        return userDao.findByEmail(email);
    }

    /** Trims spaces and lower-cases the email, so "Max@Mail.com " and "max@mail.com" are the same user. */
    public static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
