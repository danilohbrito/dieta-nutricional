package com.dieta.authentication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dieta.authentication.dto.LoginResponse;
import com.dieta.authentication.entity.User;

class LoginServiceTest {
    @Test
    void assignsUserPermissionsToBothRoles() {
        assertEquals(Set.of("USER"), LoginService.groupsFor(User.Role.USER));
        assertEquals(Set.of("USER", "ADMIN"), LoginService.groupsFor(User.Role.ADMIN));
        assertThrows(NullPointerException.class, () -> LoginService.groupsFor(null));
    }

    @Test
    void responseDoesNotExposeTokenInToString() {
        LoginResponse response = new LoginResponse("example-token", "Bearer", 900);

        assertFalse(response.toString().contains(response.accessToken()));
    }
}