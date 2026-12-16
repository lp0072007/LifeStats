package de.lifestats.service;

/** Thrown when login or registration is rejected. The message is shown to the user. */
public class AuthException extends Exception {
    public AuthException(String message) {
        super(message);
    }
}
