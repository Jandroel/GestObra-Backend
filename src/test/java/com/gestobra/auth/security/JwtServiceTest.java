package com.gestobra.auth.security;

import com.gestobra.roles.entity.Role;
import com.gestobra.roles.entity.RoleName;
import com.gestobra.security.JwtProperties;
import com.gestobra.security.UserPrincipal;
import com.gestobra.users.entity.User;
import com.gestobra.users.entity.UserStatus;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    @Test
    void shouldGenerateAndValidateAccessToken() {
        JwtService jwtService = new JwtService(properties());
        UserPrincipal principal = UserPrincipal.from(activeAdmin());

        String token = jwtService.generateAccessToken(principal);

        assertThat(jwtService.extractUsername(token)).isEqualTo("admin@gestobra.demo");
        assertThat(jwtService.isTokenValid(token, principal)).isTrue();
        assertThat(jwtService.isRefreshToken(token)).isFalse();
    }

    @Test
    void shouldGenerateRefreshToken() {
        JwtService jwtService = new JwtService(properties());
        UserPrincipal principal = UserPrincipal.from(activeAdmin());

        String token = jwtService.generateRefreshToken(principal);

        assertThat(jwtService.isRefreshToken(token)).isTrue();
    }

    private JwtProperties properties() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test_secret_with_more_than_64_characters_for_hs256_token_signing");
        properties.setExpirationMinutes(60);
        properties.setRefreshExpirationDays(7);
        return properties;
    }

    private User activeAdmin() {
        Role role = new Role();
        role.setName(RoleName.ADMIN);
        role.setDescription("Admin");

        User user = new User();
        user.setFirstName("Ana");
        user.setLastName("Torres");
        user.setEmail("admin@gestobra.demo");
        user.setPasswordHash("hash");
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(Set.of(role));
        return user;
    }
}
