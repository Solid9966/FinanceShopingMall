package com.hanaro.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        String email,
        String role
) {
}
