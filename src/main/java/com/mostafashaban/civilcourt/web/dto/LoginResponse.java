package com.mostafashaban.civilcourt.web.dto;

public record LoginResponse(String token, String tokenType, long expiresInSeconds, UserResponse user) {
}
