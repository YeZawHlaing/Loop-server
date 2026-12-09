package com.server.loop.dto.auth.response;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        Long userId,
        String username,
        String email,
        String role
) {}
