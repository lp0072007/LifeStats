package de.lifestats.service;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

/**
 * Hashes and checks passwords with Argon2id (library de.mkammerer:argon2-jvm).
 *
 * The result of hash() is one string like
 *   $argon2id$v=19$m=19456,t=2,p=1$<salt>$<hash>
 * It already contains a new random salt and the settings, so we store this
 * one string in users.password_hash and verify() can read everything back from it.
 */
public final class PasswordHasher {
    /** Minimum recommendation (OWASP): 19 MiB memory, 2 iterations, parallelism 1. */
    private static final int MEMORY_KIB = 19 * 1024; // 19 MiB = 19456 KiB
    private static final int ITERATIONS = 2;
    private static final int PARALLELISM = 1;

    private PasswordHasher() {
    }

    public static String hash(String password) {
        Argon2 argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
        char[] chars = password.toCharArray();
        try {
            return argon2.hash(ITERATIONS, MEMORY_KIB, PARALLELISM, chars);
        } finally {
            argon2.wipeArray(chars); // remove the plain password from memory
        }
    }

    public static boolean verify(String storedHash, String password) {
        Argon2 argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
        char[] chars = password.toCharArray();
        try {
            return argon2.verify(storedHash, chars);
        } finally {
            argon2.wipeArray(chars);
        }
    }
}
