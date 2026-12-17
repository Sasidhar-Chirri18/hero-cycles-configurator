package com.herocycles.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresInMs,
        UserSummaryDto user
) {}
