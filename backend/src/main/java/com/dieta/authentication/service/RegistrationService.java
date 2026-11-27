package com.dieta.authentication.service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.dieta.authentication.dto.RegistrationRequest;
import com.dieta.authentication.entity.EmailConfirmationToken;
import com.dieta.authentication.entity.User;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class RegistrationService {
    @Inject
    EntityManager entityManager;

    @Inject
    Mailer mailer;

    @ConfigProperty(name = "app.confirmation-url")
    String confirmationUrl;

    @Transactional
    public void register(RegistrationRequest request) {
        String normalizedEmail = request.email().toLowerCase(Locale.ROOT);
        char[] password = request.password().toCharArray();
        String passwordHash;
        try {
            passwordHash = BcryptUtil.bcryptHash(password, 12);
        } finally {
            Arrays.fill(password, '\0');
        }

        UUID userId = UUID.randomUUID();
        int inserted = entityManager.createNativeQuery(
                        "INSERT INTO users (id, email, normalized_email, password_hash, role, status) "
                                + "VALUES (:id, :email, :normalizedEmail, :passwordHash, 'USER', 'PENDING_CONFIRMATION') "
                                + "ON CONFLICT (normalized_email) DO NOTHING")
                .setParameter("id", userId)
                .setParameter("email", request.email())
                .setParameter("normalizedEmail", normalizedEmail)
                .setParameter("passwordHash", passwordHash)
                .executeUpdate();
        if (inserted == 0) {
            return;
        }

        String rawToken = ConfirmationTokens.generate();
        EmailConfirmationToken token = new EmailConfirmationToken();
        token.user = entityManager.getReference(User.class, userId);
        token.tokenHash = ConfirmationTokens.hash(rawToken);
        token.expiresAt = ConfirmationTokens.expiresAt();
        entityManager.persist(token);
        entityManager.flush();

        mailer.send(Mail.withText(request.email(), "Confirme seu cadastro",
                "Para confirmar seu cadastro, acesse o link abaixo. O link expira em 24 horas.\n\n"
                        + confirmationLink(rawToken)));
    }

    String confirmationLink(String rawToken) {
        URI base = URI.create(confirmationUrl);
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