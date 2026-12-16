package de.lifestats.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorTest {

    @Test
    void goodPasswordHasNoErrors() {
        assertTrue(PasswordValidator.validate("Sommer#2026").isEmpty());
    }

    @Test
    void tooShort() {
        assertTrue(PasswordValidator.validate("Ab1!").contains("at least 8 characters"));
    }

    @Test
    void missingUpperCase() {
        assertFalse(PasswordValidator.validate("sommer#2026").isEmpty());
    }

    @Test
    void missingSpecialCharacter() {
        assertFalse(PasswordValidator.validate("Sommer2026").isEmpty());
    }

    @Test
    void missingNumber() {
        assertFalse(PasswordValidator.validate("Sommer#abc").isEmpty());
    }

    @Test
    void commonPasswordIsRejected() {
        assertTrue(PasswordValidator.validate("password")
                .contains("not one of the 100 most used passwords"));
    }
}
