package com.coffeee.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashesAndVerifiesBcryptPasswords() {
        String hash = PasswordUtil.hashPassword("Coffee@123");
        assertTrue(PasswordUtil.isBcryptHash(hash));
        assertTrue(PasswordUtil.verifyPassword("Coffee@123", hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPass", hash));
    }

    @Test
    void supportsLegacyPlaintextVerification() {
        assertFalse(PasswordUtil.isBcryptHash("legacy123"));
        assertTrue(PasswordUtil.verifyPassword("legacy123", "legacy123"));
        assertFalse(PasswordUtil.verifyPassword("other", "legacy123"));
    }

    @Test
    void rejectsEmptyOrNullInputs() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(""));
        assertFalse(PasswordUtil.verifyPassword(null, "abc"));
        assertFalse(PasswordUtil.verifyPassword("abc", null));
        assertFalse(PasswordUtil.verifyPassword("abc", ""));
    }
}
