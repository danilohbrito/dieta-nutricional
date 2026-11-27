package com.dieta.authentication.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class PasswordResetTokensTest {
    @Test
    void expiresAfterThirtyMinutes() {
        OffsetDateTime before = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(30);
        OffsetDateTime expiresAt = ConfirmationTokens.passwordResetExpiresAt();
        OffsetDateTime after = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(30);

        assertFalse(expiresAt.isBefore(before));
        assertFalse(expiresAt.isAfter(after));
    }

    @Test
    void rejectsMalformedTokens() {
        PasswordResetService service = new PasswordResetService();

        assertFalse(service.reset(null, "password123"));
        assertFalse(service.reset("invalid", "password123"));
    }

    @Test
    void resetLinkUsesFragmentAndRequiresHttpsOutsideLocalhost() {
        String token = ConfirmationTokens.generate();

        assertEquals("https://example.com/reset#token=" + token,
                ConfirmationTokens.link("https://example.com/reset", token));
        assertThrows(IllegalStateException.class, () -> ConfirmationTokens.link("http://example.com/reset", token));
    }
}