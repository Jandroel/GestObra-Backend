package com.gestobra.common.mapper;

import com.gestobra.common.dto.UserBriefResponse;
import com.gestobra.users.entity.User;

public final class UserBriefMapper {

    private UserBriefMapper() {
    }

    public static UserBriefResponse toBrief(User user) {
        if (user == null) {
            return null;
        }
        return new UserBriefResponse(
                user.getId(),
                "%s %s".formatted(user.getFirstName(), user.getLastName()).trim(),
                user.getEmail()
        );
    }
}
