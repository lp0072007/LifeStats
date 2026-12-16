package de.lifestats.service;

import com.google.gson.Gson;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Checks the password rules:
 * 1. at least 8 characters
 * 2. at least one upper-case and one lower-case letter
 * 3. at least one special character
 * 4. at least one number
 * 5. not in the top 100 most used passwords (top100-passwords.json)
 */
public final class PasswordValidator {
    private static final int MIN_LENGTH = 8;
    private static final Set<String> COMMON_PASSWORDS = loadCommonPasswords();

    private PasswordValidator() {
    }

    /** Returns a list of rules the password breaks. An empty list means the password is fine. */
    public static List<String> validate(String password) {
        List<String> errors = new ArrayList<>();
        if (password == null) {
            password = "";
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isWhitespace(c)) {
                hasSpecial = true;
            }
        }

        if (password.length() < MIN_LENGTH) {
            errors.add("at least " + MIN_LENGTH + " characters");
        }
        if (!hasUpper || !hasLower) {
            errors.add("at least one upper-case and one lower-case letter");
        }
        if (!hasSpecial) {
            errors.add("at least one special character (e.g. ! ? # $)");
        }
        if (!hasDigit) {
            errors.add("at least one number");
        }
        // Compared in lower case, so "Password" counts as "password" too
        if (COMMON_PASSWORDS.contains(password.toLowerCase(Locale.ROOT))) {
            errors.add("not one of the 100 most used passwords");
        }
        return errors;
    }

    private static Set<String> loadCommonPasswords() {
        try (InputStream in = PasswordValidator.class.getResourceAsStream("/top100-passwords.json")) {
            if (in == null) {
                throw new IllegalStateException("top100-passwords.json is missing in src/main/resources");
            }
            String[] passwords = new Gson().fromJson(
                    new InputStreamReader(in, StandardCharsets.UTF_8), String[].class);
            Set<String> set = new HashSet<>();
            for (String p : passwords) {
                set.add(p.toLowerCase(Locale.ROOT));
            }
            return set;
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not read top100-passwords.json", e);
        }
    }
}
