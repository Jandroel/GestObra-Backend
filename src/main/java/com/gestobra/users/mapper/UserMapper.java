package com.gestobra.users.mapper;

import com.gestobra.auth.dto.CurrentUserResponse;
import com.gestobra.roles.entity.Permission;
import com.gestobra.roles.entity.Role;
import com.gestobra.users.dto.UserResponse;
import com.gestobra.users.entity.User;

import java.util.Set;
import java.util.stream.Collectors;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                fullName(user),
                user.getEmail(),
                user.getPhone(),
                user.getStatus(),
                roleNames(user),
                permissionCodes(user),
                user.getLastLoginAt(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public static CurrentUserResponse toCurrentUser(User user) {
        return new CurrentUserResponse(
                user.getId(),
                fullName(user),
                user.getEmail(),
                roleNames(user),
                permissionCodes(user)
        );
    }

    private static String fullName(User user) {
        return "%s %s".formatted(user.getFirstName(), user.getLastName()).trim();
    }

    private static Set<String> roleNames(User user) {
        return user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());
    }

    public static Set<String> permissionCodes(User user) {
        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getCode)
                .collect(Collectors.toSet());
    }

    public static Set<String> authorityNames(User user) {
        Set<String> authorities = roleNames(user).stream()
                .map(role -> "ROLE_" + role)
                .collect(Collectors.toSet());
        authorities.addAll(permissionCodes(user));
        return authorities;
    }
}
