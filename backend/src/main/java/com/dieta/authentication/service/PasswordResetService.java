package com.dieta.authentication.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.dieta.authentication.entity.PasswordResetToken;
import com.dieta.authentication.entity.User;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PasswordResetService {
    @Inject
    EntityManager entityManager;

    @Inject
    Mailer mailer;

    @ConfigProperty(name = "app.password-reset-url")
    String passwordResetUrl;

    @Transactional
    public void request(String email) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        if (normalizedEmail.length() > 320) {
            return;
        }

        User user = entityManager.createQuery(
                        "SELECT account FROM User account WHERE account.normalizedEmail = :email", User.class)
                .setParameter("email", normalizedEmail)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .setMaxResults(1)
                .getResultList().stream().findFirst().orElse(null);
        if (user == null || user.status != User.Status.CONFIRMED || user.deletedAt != null) {
            return;
        }

        String rawToken = ConfirmationTokens.generate();
        PasswordResetToken token = new PasswordResetToken();
        token.user = user;
        token.tokenHash = ConfirmationTokens.hash(rawToken);
        token.expiresAt = ConfirmationTokens.passwordResetExpiresAt();
        entityManager.persist(token);
        entityManager.flush();

        mailer.send(Mail.withText(user.email, "Recuperacao de senha",
                "Para redefinir sua senha, acesse o link abaixo. O link expira em 30 minutos.\n\n"
                        + ConfirmationTokens.link(passwordResetUrl, rawToken)));
    }

    @Transactional
    public boolean reset(String rawToken, String newPassword) {
        if (rawToken == null || !rawToken.matches("[A-Za-z0-9_-]{43}")) {
            return false;
        }

        String tokenHash = ConfirmationTokens.hash(rawToken);
        UUID userId = entityManager.createQuery(
                        "SELECT token.user.id FROM PasswordResetToken token WHERE token.tokenHash = :hash", UUID.class)
                .setParameter("hash", tokenHash)
                .setMaxResults(1)
                .getResultList().stream().findFirst().orElse(null);
        if (userId == null) {
            return false;
        }

        User user = entityManager.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
        PasswordResetToken token = entityManager.createQuery(
                        "SELECT token FROM PasswordResetToken token WHERE token.tokenHash = :hash", PasswordResetToken.class)
                .setParameter("hash", tokenHash)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .setMaxResults(1)
                .getResultList().stream().findFirst().orElse(null);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (user == null || user.status != User.Status.CONFIRMED || user.deletedAt != null
                || token == null || token.consumedAt != null || !token.expiresAt.isAfter(now)) {
            return false;
        }

        char[] password = newPassword.toCharArray();
        try {
            user.passwordHash = BcryptUtil.bcryptHash(password, 12);
        } finally {
            Arrays.fill(password, '\0');
        }
        entityManager.createQuery(
                        "UPDATE PasswordResetToken token SET token.consumedAt = :now "
                                + "WHERE token.user.id = :userId AND token.consumedAt IS NULL")
                .setParameter("now", now)
                .setParameter("userId", userId)
                .executeUpdate();
        return true;
    }
}