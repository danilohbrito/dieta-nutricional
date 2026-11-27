package com.dieta.authentication.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.function.BooleanSupplier;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class LoginAttemptService {
    public enum Result {
        SUCCEEDED, FAILED, BLOCKED
    }

    @Inject
    EntityManager entityManager;

    @Transactional
    public Result attempt(String ipAddress, String normalizedEmail, BooleanSupplier verifyCredentials) {
        entityManager.createNativeQuery(
                        "SELECT CAST(pg_advisory_xact_lock(hashtextextended(host(CAST(:ip AS inet)), 0)) AS text)")
                .setParameter("ip", ipAddress)
                .getSingleResult();

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        Number activeBlocks = (Number) entityManager.createNativeQuery(
                        "SELECT COUNT(*) FROM blocked_ips "
                    + "WHERE ip_address = CAST(host(CAST(:ip AS inet)) AS inet) AND active = true AND expires_at > :now")
                .setParameter("ip", ipAddress)
                .setParameter("now", now)
                .getSingleResult();
        if (activeBlocks.longValue() > 0) {
            return Result.BLOCKED;
        }

        boolean succeeded = verifyCredentials.getAsBoolean();
        entityManager.createNativeQuery(
                        "INSERT INTO login_attempts (id, ip_address, normalized_email, succeeded, failure_reason, attempted_at) "
                    + "VALUES (:id, CAST(host(CAST(:ip AS inet)) AS inet), :email, :succeeded, :reason, :now)")
                .setParameter("id", UUID.randomUUID())
                .setParameter("ip", ipAddress)
                .setParameter("email", normalizedEmail != null && normalizedEmail.length() <= 320 ? normalizedEmail : null)
                .setParameter("succeeded", succeeded)
                .setParameter("reason", succeeded ? null : "INVALID_CREDENTIALS")
                .setParameter("now", now)
                .executeUpdate();
        if (succeeded) {
            return Result.SUCCEEDED;
        }

        Number failures = (Number) entityManager.createNativeQuery(
                        "SELECT COUNT(*) FROM login_attempts WHERE ip_address = CAST(host(CAST(:ip AS inet)) AS inet) "
                                + "AND succeeded = false AND attempted_at >= :windowStart AND attempted_at <= :now")
                .setParameter("ip", ipAddress)
                .setParameter("windowStart", LoginAttemptPolicy.windowStart(now))
                .setParameter("now", now)
                .getSingleResult();
        if (!LoginAttemptPolicy.shouldBlock(failures.longValue())) {
            return Result.FAILED;
        }

        entityManager.createNativeQuery(
                        "INSERT INTO blocked_ips (ip_address, blocked_at, expires_at, reason, active) "
                    + "VALUES (CAST(host(CAST(:ip AS inet)) AS inet), :now, :expiresAt, 'LOGIN_FAILURES', true) "
                                + "ON CONFLICT (ip_address) DO UPDATE SET blocked_at = EXCLUDED.blocked_at, "
                                + "expires_at = EXCLUDED.expires_at, reason = EXCLUDED.reason, active = true")
                .setParameter("ip", ipAddress)
                .setParameter("now", now)
                .setParameter("expiresAt", LoginAttemptPolicy.blockExpiresAt(now))
                .executeUpdate();
        return Result.BLOCKED;
    }
}