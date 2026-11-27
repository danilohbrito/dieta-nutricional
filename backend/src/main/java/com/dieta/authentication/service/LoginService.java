package com.dieta.authentication.service;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.dieta.authentication.dto.LoginRequest;
import com.dieta.authentication.dto.LoginResponse;
import com.dieta.authentication.entity.User;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class LoginService {
    private static final long TOKEN_LIFESPAN_SECONDS = 900;

    @Inject
    EntityManager entityManager;

    @Inject
    LoginAttemptService attempts;

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    private String dummyPasswordHash;

    @PostConstruct
    void initialize() {
        char[] dummyPassword = UUID.randomUUID().toString().toCharArray();
        try {
            dummyPasswordHash = BcryptUtil.bcryptHash(dummyPassword, 12);
        } finally {
            Arrays.fill(dummyPassword, '\0');
        }
    }

    public record Outcome(LoginAttemptService.Result result, LoginResponse response) {
    }

    public Outcome login(String ipAddress, LoginRequest request) {
        String normalizedEmail = request.email().toLowerCase(Locale.ROOT);
        AtomicReference<User> authenticatedUser = new AtomicReference<>();
        LoginAttemptService.Result result = attempts.attempt(ipAddress, normalizedEmail, () -> {
            User user = entityManager.createQuery(
                            "SELECT account FROM User account WHERE account.normalizedEmail = :email", User.class)
                    .setParameter("email", normalizedEmail)
                    .setMaxResults(1)
                    .getResultList().stream().findFirst().orElse(null);
            char[] password = request.password().toCharArray();
            boolean matches;
            try {
                matches = BcryptUtil.matches(password, user == null ? dummyPasswordHash : user.passwordHash);
            } finally {
                Arrays.fill(password, '\0');
            }
            if (matches && user != null && user.status == User.Status.CONFIRMED && user.deletedAt == null) {
                authenticatedUser.set(user);
                return true;
            }
            return false;
        });
        if (result != LoginAttemptService.Result.SUCCEEDED) {
            return new Outcome(result, null);
        }

        User user = authenticatedUser.get();
        String jwt = Jwt.issuer(issuer)
                .subject(user.id.toString())
                .groups(groupsFor(user.role))
                .expiresIn(TOKEN_LIFESPAN_SECONDS)
                .sign();
        return new Outcome(result, new LoginResponse(jwt, "Bearer", TOKEN_LIFESPAN_SECONDS));
    }

    static Set<String> groupsFor(User.Role role) {
        return switch (role) {
            case USER -> Set.of("USER");
            case ADMIN -> Set.of("USER", "ADMIN");
        };
    }
}