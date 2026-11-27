package com.dieta.authentication.service;

import java.time.Duration;
import java.time.OffsetDateTime;

final class LoginAttemptPolicy {
    static final int MAX_FAILURES = 3;
    static final Duration FAILURE_WINDOW = Duration.ofMinutes(15);
    static final Duration BLOCK_DURATION = Duration.ofMinutes(30);

    private LoginAttemptPolicy() {
    }

    static OffsetDateTime windowStart(OffsetDateTime now) {
        return now.minus(FAILURE_WINDOW);
    }

    static boolean shouldBlock(long failuresInWindow) {
        return failuresInWindow >= MAX_FAILURES;
    }

    static OffsetDateTime blockExpiresAt(OffsetDateTime now) {
        return now.plus(BLOCK_DURATION);
    }

    static boolean isBlocked(boolean active, OffsetDateTime expiresAt, OffsetDateTime now) {
        return active && expiresAt.isAfter(now);
    }
}