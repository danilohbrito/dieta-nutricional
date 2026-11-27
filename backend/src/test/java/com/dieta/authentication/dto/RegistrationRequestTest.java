package com.dieta.authentication.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class RegistrationRequestTest {
    @Test
    void acceptsValidRegistrationAndRejectsInvalidFields() {
        try (ValidatorFactory factory = Validation.byProvider(HibernateValidator.class)
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory()) {
            Validator validator = factory.getValidator();

            assertTrue(validator.validate(new RegistrationRequest("pessoa@example.com", "senha123")).isEmpty());
            assertFalse(validator.validate(new RegistrationRequest("", "senha123")).isEmpty());
            assertFalse(validator.validate(new RegistrationRequest("email-invalido", "senha123")).isEmpty());
            assertFalse(validator.validate(new RegistrationRequest("pessoa@example.com", "1234567")).isEmpty());
            assertFalse(validator.validate(new RegistrationRequest("pessoa@example.com", "a".repeat(73))).isEmpty());
        }
    }

    @Test
    void toStringDoesNotExposeCredentials() {
        RegistrationRequest request = new RegistrationRequest("pessoa@example.com", "senha123");

        assertFalse(request.toString().contains(request.email()));
        assertFalse(request.toString().contains(request.password()));
    }

    @Test
    void validatesPasswordResetInputsAndRedactsSecrets() {
        try (ValidatorFactory factory = Validation.byProvider(HibernateValidator.class)
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory()) {
            Validator validator = factory.getValidator();
            String token = "a".repeat(43);
            PasswordResetRequest request = new PasswordResetRequest("pessoa@example.com");
            PasswordResetConfirmation confirmation = new PasswordResetConfirmation(token, "senha123");

            assertTrue(validator.validate(request).isEmpty());
            assertFalse(validator.validate(new PasswordResetRequest("invalido")).isEmpty());
            assertTrue(validator.validate(confirmation).isEmpty());
            assertFalse(validator.validate(new PasswordResetConfirmation("invalido", "senha123")).isEmpty());
            assertFalse(validator.validate(new PasswordResetConfirmation(token, "curta")).isEmpty());
            assertFalse(request.toString().contains(request.email()));
            assertFalse(confirmation.toString().contains(token));
            assertFalse(confirmation.toString().contains(confirmation.password()));
        }
    }

    @Test
    void validatesLoginInputsAndRedactsCredentials() {
        try (ValidatorFactory factory = Validation.byProvider(HibernateValidator.class)
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory()) {
            Validator validator = factory.getValidator();
            LoginRequest request = new LoginRequest("pessoa@example.com", "senha123");

            assertTrue(validator.validate(request).isEmpty());
            assertFalse(validator.validate(new LoginRequest("invalido", "senha123")).isEmpty());
            assertFalse(validator.validate(new LoginRequest("pessoa@example.com", "curta")).isEmpty());
            assertFalse(request.toString().contains(request.email()));
            assertFalse(request.toString().contains(request.password()));
        }
    }
}