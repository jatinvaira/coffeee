package com.coffeee.util;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding-window login rate limiter to mitigate brute-force attacks.
 */
public class LoginAttemptService {

    public static final int MAX_ATTEMPTS = 5;
    public static final long LOCK_DURATION_SECONDS = 15 * 60L;

    private record AttemptRecord(int failures, Instant windowStart, Instant lockedUntil) {
    }

    private final Map<String, AttemptRecord> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    public LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    public boolean isBlocked(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        AttemptRecord record = attempts.get(key.toLowerCase());
        if (record == null || record.lockedUntil() == null) {
            return false;
        }
        if (clock.instant().isBefore(record.lockedUntil())) {
            return true;
        }
        attempts.remove(key.toLowerCase());
        return false;
    }

    public long remainingLockSeconds(String key) {
        AttemptRecord record = attempts.get(key.toLowerCase());
        if (record == null || record.lockedUntil() == null) {
            return 0;
        }
        long diff = record.lockedUntil().getEpochSecond() - clock.instant().getEpochSecond();
        return Math.max(0, diff);
    }

    public void recordFailure(String key) {
        if (key == null || key.isBlank()) {
            return;
        }
        String normalized = key.toLowerCase();
        Instant now = clock.instant();
        attempts.compute(normalized, (k, current) -> {
            if (current == null || now.isAfter(current.windowStart().plusSeconds(LOCK_DURATION_SECONDS))) {
                return new AttemptRecord(1, now, null);
            }
            int nextFailures = current.failures() + 1;
            Instant lockedUntil = nextFailures >= MAX_ATTEMPTS
                    ? now.plusSeconds(LOCK_DURATION_SECONDS)
                    : current.lockedUntil();
            return new AttemptRecord(nextFailures, current.windowStart(), lockedUntil);
        });
    }

    public void recordSuccess(String key) {
        if (key != null && !key.isBlank()) {
            attempts.remove(key.toLowerCase());
        }
    }
}
