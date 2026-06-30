package com.gestobra.users.service;

import com.gestobra.common.exception.ConflictException;
import com.gestobra.roles.entity.Role;
import com.gestobra.roles.entity.RoleName;
import com.gestobra.roles.repository.RoleRepository;
import com.gestobra.users.dto.UserCreateRequest;
import com.gestobra.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    RoleRepository roleRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    @Test
    void shouldBlockDuplicatedEmail() {
        UserCreateRequest request = new UserCreateRequest(
                "Ana",
                "Torres",
                "admin@gestobra.demo",
                "Demo1234!",
                null,
                Set.of(UUID.randomUUID())
        );
        when(userRepository.existsByEmailIgnoreCase("admin@gestobra.demo")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Email is already registered");
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldCreateUserWithRoles() {
        UUID roleId = UUID.randomUUID();
        Role role = new Role();
        role.setName(RoleName.ADMIN);
        role.setDescription("Admin");
        UserCreateRequest request = new UserCreateRequest(
                "Ana",
                "Torres",
                "admin@gestobra.demo",
                "Demo1234!",
                null,
                Set.of(roleId)
        );
        when(userRepository.existsByEmailIgnoreCase("admin@gestobra.demo")).thenReturn(false);
        when(roleRepository.findAllById(Set.of(roleId))).thenReturn(List.of(role));
        when(passwordEncoder.encode("Demo1234!")).thenReturn("hash");
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        userService.create(request);

        verify(userRepository).save(argThat(user ->
                user.getEmail().equals("admin@gestobra.demo")
                        && user.getPasswordHash().equals("hash")
                        && user.getRoles().contains(role)
        ));
    }
}
