package com.gestobra.auth.service;

import com.gestobra.auth.dto.*;
import com.gestobra.auth.security.JwtService;
import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.security.UserPrincipal;
import com.gestobra.users.entity.User;
import com.gestobra.users.entity.UserStatus;
import com.gestobra.users.mapper.UserMapper;
import com.gestobra.users.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ensureActive(user);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        UserPrincipal principal = UserPrincipal.from(user);
        return new LoginResponse(
                jwtService.generateAccessToken(principal),
                jwtService.generateRefreshToken(principal),
                "Bearer",
                jwtService.accessTokenExpiresInSeconds(),
                UserMapper.toResponse(user)
        );
    }

    @Transactional(readOnly = true)
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        if (!jwtService.isRefreshToken(request.refreshToken())) {
            throw new BusinessRuleException("Invalid refresh token");
        }
        String email = jwtService.extractUsername(request.refreshToken());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ensureActive(user);

        UserPrincipal principal = UserPrincipal.from(user);
        return new LoginResponse(
                jwtService.generateAccessToken(principal),
                request.refreshToken(),
                "Bearer",
                jwtService.accessTokenExpiresInSeconds(),
                UserMapper.toResponse(user)
        );
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse currentUser(UserPrincipal principal) {
        return UserMapper.toCurrentUser(principal.getUser());
    }

    @Transactional
    public void changePassword(UserPrincipal principal, ChangePasswordRequest request) {
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    public void logout() {
        // Stateless JWT logout is handled client-side in Phase 1.
    }

    private void ensureActive(User user) {
        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new BusinessRuleException("User is inactive");
        }
        if (user.getStatus() == UserStatus.LOCKED) {
            throw new BusinessRuleException("User is locked");
        }
    }
}
