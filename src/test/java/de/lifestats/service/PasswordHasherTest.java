package de.lifestats.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashUsesArgon2idWithOurSettings() {
        String hash = PasswordHasher.hash("Sommer#2026");
        assertTrue(hash.startsWith("$argon2id$v=19$m=19456,t=2,p=1$"), hash);
    }

    @Test
    void samePasswordGivesDifferentHashBecauseOfSalt() {
        assertNotEquals(PasswordHasher.hash("Sommer#2026"), PasswordHasher.hash("Sommer#2026"));
    }

    @Test
    void verifyChecksThePassword() {
        String hash = PasswordHasher.hash("Sommer#2026");
        assertTrue(PasswordHasher.verify(hash, "Sommer#2026"));
        assertFalse(PasswordHasher.verify(hash, "Sommer#2027"));
    }
}
