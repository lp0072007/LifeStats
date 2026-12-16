package de.lifestats.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailValidatorTest {

    @Test
    void validEmails() {
        assertTrue(EmailValidator.isValid("max@example.com"));
        assertTrue(EmailValidator.isValid("max.mustermann@htl-hl.ac.at"));
    }

    @Test
    void invalidEmails() {
        assertFalse(EmailValidator.isValid(""));
        assertFalse(EmailValidator.isValid("max"));
        assertFalse(EmailValidator.isValid("max@example"));
        assertFalse(EmailValidator.isValid("max @example.com"));
    }
}
