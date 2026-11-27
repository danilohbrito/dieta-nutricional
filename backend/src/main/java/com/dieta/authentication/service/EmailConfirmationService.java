package com.dieta.authentication.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import com.dieta.authentication.entity.EmailConfirmationToken;
import com.dieta.authentication.entity.User;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class EmailConfirmationService {
    @Inject
    EntityManager entityManager;

    @Transactional
    public boolean confirm(String rawToken) {
        if (rawToken == null || !rawToken.matches("[A-Za-z0-9_-]{43}")) {
            return false;
        }

        EmailConfirmationToken token = entityManager.createQuery(
                        "SELECT token FROM EmailConfirmationToken token WHERE token.tokenHash = :hash",
                        EmailConfirmationToken.class)
                .setParameter("hash", ConfirmationTokens.hash(rawToken))
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst()
                .orElse(null);

        if (token == null || token.consumedAt != null) {
            return false;
        }

        entityManager.refresh(token.user, LockModeType.PESSIMISTIC_WRITE);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (!token.expiresAt.isAfter(now) || token.user.status != User.Status.PENDING_CONFIRMATION
                || token.user.deletedAt != null) {
            return false;
        }

        token.consumedAt = now;
        token.user.status = User.Status.CONFIRMED;
        return true;
    }
}