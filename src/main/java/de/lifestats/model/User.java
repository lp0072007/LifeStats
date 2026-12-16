package de.lifestats.model;

/**
 * A logged-in user. The password hash is deliberately not stored here,
 * so it never travels through the UI code.
 */
public record User(int id, String email) {
}
