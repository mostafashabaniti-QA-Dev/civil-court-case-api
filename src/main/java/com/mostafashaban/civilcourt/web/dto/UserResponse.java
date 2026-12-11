package com.mostafashaban.civilcourt.web.dto;

import com.mostafashaban.civilcourt.domain.AppUser;
import com.mostafashaban.civilcourt.domain.Role;

public record UserResponse(Long id, String username, String fullName, Role role, boolean enabled) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getFullName(),
                user.getRole(), user.isEnabled());
    }
}
