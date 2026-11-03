package com.coffeee.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void validatesEmailsAndPhones() {
        assertTrue(ValidationUtil.isValidEmail("user@coffeee.com"));
        assertFalse(ValidationUtil.isValidEmail("bad-email"));
        assertTrue(ValidationUtil.isValidPhone("9876543210"));
        assertFalse(ValidationUtil.isValidPhone("12345"));
        assertFalse(ValidationUtil.isValidPhone("98765abcde"));
    }

    @Test
    void parsesPositivePricesAndIntRanges() {
        assertEquals(new BigDecimal("149.50"), ValidationUtil.parsePositivePrice("149.50").orElseThrow());
        assertTrue(ValidationUtil.parsePositivePrice("0").isEmpty());
        assertTrue(ValidationUtil.parsePositivePrice("-10").isEmpty());
        assertTrue(ValidationUtil.parsePositivePrice("12.345").isEmpty());

        assertEquals(5, ValidationUtil.parseIntInRange("5", 1, 20).orElseThrow());
        assertTrue(ValidationUtil.parseIntInRange("21", 1, 20).isEmpty());
    }

    @Test
    void validatesDatesTimesAndImagePaths() {
        assertTrue(ValidationUtil.parseFutureOrTodayDate(LocalDate.now().toString()).isPresent());
        assertTrue(ValidationUtil.parseFutureOrTodayDate(LocalDate.now().minusDays(1).toString()).isEmpty());
        assertTrue(ValidationUtil.parseTime("14:30").isPresent());
        assertTrue(ValidationUtil.parseTime("25:99").isEmpty());

        assertEquals("image/menu-2.png", ValidationUtil.sanitizeImagePath("image/menu-2.png"));
        assertEquals("image/menu-1.png", ValidationUtil.sanitizeImagePath("javascript:alert(1)"));
    }
}
