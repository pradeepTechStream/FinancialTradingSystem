package com.financial.trading.frontend.model;

public record AuthResponse(
        String token,
        String tokenType,
        String username,
        String role,
        long expiresIn
) {}