package com.coffeee.util;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {

    @Test
    void locksOutAfterMaxAttemptsAndResetsOnExpiryOrSuccess() {
        AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2026-12-12T10:00:00Z"));
        Clock clock = new Clock() {
            @Override
            public ZoneOffset getZone() { return ZoneOffset.UTC; }
            @Override
            public Clock withZone(java.time.ZoneId zone) { return this; }
            @Override
            public Instant instant() { return now.get(); }
        };

        LoginAttemptService service = new LoginAttemptService(clock);
        String key = "user@coffeee.com|127.0.0.1";

        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS - 1; i++) {
            service.recordFailure(key);
            assertFalse(service.isBlocked(key));
        }

        service.recordFailure(key);
        assertTrue(service.isBlocked(key));
        assertTrue(service.remainingLockSeconds(key) > 0);

        // Advance past 15-minute lock
        now.set(now.get().plusSeconds(LoginAttemptService.LOCK_DURATION_SECONDS + 1));
        assertFalse(service.isBlocked(key));

        // Reset on success
        service.recordFailure(key);
        service.recordFailure(key);
        service.recordSuccess(key);
        assertFalse(service.isBlocked(key));
    }
}
