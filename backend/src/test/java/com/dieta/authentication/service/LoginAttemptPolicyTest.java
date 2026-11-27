package com.dieta.authentication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

class LoginAttemptPolicyTest {
    private final OffsetDateTime now = OffsetDateTime.parse("2026-01-01T12:00:00Z");

    @Test
    void blocksFromThirdFailure() {
        assertFalse(LoginAttemptPolicy.shouldBlock(0));
        assertFalse(LoginAttemptPolicy.shouldBlock(2));
        assertTrue(LoginAttemptPolicy.shouldBlock(3));
        assertTrue(LoginAttemptPolicy.shouldBlock(4));
    }

    @Test
    void usesFifteenMinuteWindowAndThirtyMinuteBlock() {
        assertEquals(OffsetDateTime.parse("2026-01-01T11:45:00Z"), LoginAttemptPolicy.windowStart(now));
        assertEquals(OffsetDateTime.parse("2026-01-01T12:30:00Z"), LoginAttemptPolicy.blockExpiresAt(now));
    }

    @Test
    void blockEndsAtItsExpirationAndRequiresActiveFlag() {
        OffsetDateTime expiresAt = LoginAttemptPolicy.blockExpiresAt(now);

        assertTrue(LoginAttemptPolicy.isBlocked(true, expiresAt, now));
        assertFalse(LoginAttemptPolicy.isBlocked(false, expiresAt, now));
        assertFalse(LoginAttemptPolicy.isBlocked(true, expiresAt, expiresAt));
        assertFalse(LoginAttemptPolicy.isBlocked(true, expiresAt, expiresAt.plusSeconds(1)));
    }
}