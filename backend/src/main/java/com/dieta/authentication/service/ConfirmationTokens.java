package com.dieta.authentication.service;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;

final class ConfirmationTokens {
    private static final SecureRandom RANDOM = new SecureRandom();

    private ConfirmationTokens() {
    }

    static String generate() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    static OffsetDateTime expiresAt() {
        return OffsetDateTime.now(ZoneOffset.UTC).plusHours(24);
    }

    static OffsetDateTime passwordResetExpiresAt() {
        return OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(30);
    }

    static String link(String url, String rawToken) {
        URI base = URI.create(url);
        boolean localHttp = "http".equalsIgnoreCase(base.getScheme())
                && ("localhost".equalsIgnoreCase(base.getHost()) || "127.0.0.1".equals(base.getHost()));
        if (!base.isAbsolute() || base.getHost() == null || base.getUserInfo() != null || base.getFragment() != null
                || !("https".equalsIgnoreCase(base.getScheme()) || localHttp)) {
            throw new IllegalStateException("Invalid confirmation URL");
        }
        try {
            return new URI(base.getScheme(), base.getUserInfo(), base.getHost(), base.getPort(),
                    base.getPath(), base.getQuery(), "token=" + rawToken).toASCIIString();
        } catch (URISyntaxException exception) {
            throw new IllegalStateException("Invalid confirmation URL", exception);
        }
    }
}