package com.mostafashaban.civilcourt.domain;

/** Application roles. Each one maps to a {@code ROLE_*} Spring Security authority. */
public enum Role {
    CITIZEN,
    COURT_CLERK,
    JUDGE,
    ADMIN
}
