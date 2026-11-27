package com.dieta.authentication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import com.dieta.authentication.dto.ConfirmationRequest;

import org.junit.jupiter.api.Test;

class ConfirmationTokensTest {
    @Test
    void generatesDistinctUrlSafeTokens() {
        String first = ConfirmationTokens.generate();
        String second = ConfirmationTokens.generate();

        assertTrue(first.matches("[A-Za-z0-9_-]{43}"));
        assertTrue(second.matches("[A-Za-z0-9_-]{43}"));
        assertNotEquals(first, second);
    }

    @Test
    void hashesTokensWithSha256() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                ConfirmationTokens.hash("abc"));
    }

    @Test
    void expiresAfterTwentyFourHours() {
        OffsetDateTime before = OffsetDateTime.now(ZoneOffset.UTC).plusHours(24);
        OffsetDateTime expiresAt = ConfirmationTokens.expiresAt();
        OffsetDateTime after = OffsetDateTime.now(ZoneOffset.UTC).plusHours(24);

        assertTrue(!expiresAt.isBefore(before) && !expiresAt.isAfter(after));
    }

    @Test
    void rejectsMalformedConfirmationTokens() {
        EmailConfirmationService service = new EmailConfirmationService();

        assertFalse(service.confirm(null));
        assertFalse(service.confirm(""));
        assertFalse(service.confirm("invalid-token"));
        assertFalse(service.confirm("!".repeat(43)));
    }

    @Test
    void confirmationRequestDoesNotExposeTokenInToString() {
        String token = ConfirmationTokens.generate();
        ConfirmationRequest request = new ConfirmationRequest(token);

        assertFalse(request.toString().contains(token));
    }

    @Test
    void buildsConfirmationLinkWithTokenInFragment() {
        RegistrationService service = new RegistrationService();
        service.confirmationUrl = "https://example.com/confirm-email";
        String token = ConfirmationTokens.generate();

        assertEquals("https://example.com/confirm-email#token=" + token, service.confirmationLink(token));
    }

    @Test
    void rejectsInsecureConfirmationLinksOutsideLocalhost() {
        RegistrationService service = new RegistrationService();
        service.confirmationUrl = "http://example.com/confirm-email";

        assertThrows(IllegalStateException.class, () -> service.confirmationLink(ConfirmationTokens.generate()));
    }
}