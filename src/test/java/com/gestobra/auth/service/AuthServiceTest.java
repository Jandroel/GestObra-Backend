package com.gestobra.auth.service;

import com.gestobra.auth.dto.LoginRequest;
import com.gestobra.auth.security.JwtService;
import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.roles.entity.Role;
import com.gestobra.roles.entity.RoleName;
import com.gestobra.users.entity.User;
import com.gestobra.users.entity.UserStatus;
import com.gestobra.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    AuthenticationManager authenticationManager;

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    JwtService jwtService;

    @InjectMocks
    AuthService authService;

    @Test
    void shouldLoginActiveUser() {
        User user = user(UserStatus.ACTIVE);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(user.getEmail(), "password"));
        when(userRepository.findByEmailIgnoreCase("admin@gestobra.demo")).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(any())).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh-token");
        when(jwtService.accessTokenExpiresInSeconds()).thenReturn(3600L);

        var response = authService.login(new LoginRequest("admin@gestobra.demo", "Demo1234!"));

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        assertThat(response.user().email()).isEqualTo("admin@gestobra.demo");
        verify(userRepository).save(user);
    }

    @Test
    void shouldRejectInactiveUser() {
        User user = user(UserStatus.INACTIVE);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(user.getEmail(), "password"));
        when(userRepository.findByEmailIgnoreCase("admin@gestobra.demo")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("admin@gestobra.demo", "Demo1234!")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("User is inactive");
    }

    @Test
    void shouldPropagateInvalidCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("bad credentials"));

        assertThatThrownBy(() -> authService.login(new LoginRequest("admin@gestobra.demo", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
        verifyNoInteractions(userRepository);
    }

    private User user(UserStatus status) {
        Role role = new Role();
        role.setName(RoleName.ADMIN);
        role.setDescription("Admin");

        User user = new User();
        user.setFirstName("Ana");
        user.setLastName("Torres");
        user.setEmail("admin@gestobra.demo");
        user.setPasswordHash("hash");
        user.setStatus(status);
        user.setRoles(Set.of(role));
        return user;
    }
}
