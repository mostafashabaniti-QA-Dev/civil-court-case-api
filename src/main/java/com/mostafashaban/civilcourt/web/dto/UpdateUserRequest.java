package com.mostafashaban.civilcourt.web.dto;

import com.mostafashaban.civilcourt.domain.Role;

/** Admin update: both fields are optional, only what is sent is changed. */
public record UpdateUserRequest(Role role, Boolean enabled) {
}
