package de.lifestats.util;

import de.lifestats.model.User;

/**
 * Remembers who is logged in while the app is running.
 *
 * Every DAO that loads user data (later: stats, entries, ...) should filter with
 * "WHERE user_id = ?" and pass Session.getCurrentUser().id(). That is how
 * a user only ever sees their own data.
 */
public final class Session {
    private static User currentUser;

    private Session() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }
}
