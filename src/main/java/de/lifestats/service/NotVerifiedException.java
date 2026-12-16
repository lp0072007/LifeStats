package de.lifestats.service;

/** Thrown by login when email and password are right, but the email is not verified yet. */
public class NotVerifiedException extends AuthException {
    public NotVerifiedException(String message) {
        super(message);
    }
}
