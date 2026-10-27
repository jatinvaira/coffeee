package com.coffeee.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Input validation and parsing helpers shared across servlets.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    private ValidationUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static Optional<BigDecimal> parsePositivePrice(String raw) {
        if (isBlank(raw)) {
            return Optional.empty();
        }
        try {
            BigDecimal price = new BigDecimal(raw.trim());
            if (price.compareTo(BigDecimal.ZERO) > 0 && price.scale() <= 2) {
                return Optional.of(price);
            }
        } catch (NumberFormatException ignored) {
        }
        return Optional.empty();
    }

    public static Optional<Integer> parseIntInRange(String raw, int min, int max) {
        if (isBlank(raw)) {
            return Optional.empty();
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val >= min && val <= max) {
                return Optional.of(val);
            }
        } catch (NumberFormatException ignored) {
        }
        return Optional.empty();
    }

    public static Optional<LocalDate> parseFutureOrTodayDate(String raw) {
        if (isBlank(raw)) {
            return Optional.empty();
        }
        try {
            LocalDate date = LocalDate.parse(raw.trim());
            if (!date.isBefore(LocalDate.now())) {
                return Optional.of(date);
            }
        } catch (DateTimeParseException ignored) {
        }
        return Optional.empty();
    }

    public static Optional<LocalTime> parseTime(String raw) {
        if (isBlank(raw)) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalTime.parse(raw.trim()));
        } catch (DateTimeParseException ignored) {
            return Optional.empty();
        }
    }

    public static String sanitizeImagePath(String raw) {
        String trimmed = trim(raw);
        if (trimmed.isEmpty()) {
            return "image/menu-1.png";
        }
        String lower = trimmed.toLowerCase();
        if (lower.startsWith("image/") || lower.startsWith("uploads/")
                || lower.startsWith("https://") || lower.startsWith("http://")) {
            return trimmed;
        }
        return "image/menu-1.png";
    }
}
