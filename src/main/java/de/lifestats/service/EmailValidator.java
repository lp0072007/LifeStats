package de.lifestats.service;

import java.util.regex.Pattern;

/** Checks that a text looks like an email address: something@domain.tld */
public final class EmailValidator {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private EmailValidator() {
    }

    public static boolean isValid(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }
}
