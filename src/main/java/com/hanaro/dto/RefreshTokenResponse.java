package com.hanaro.dto;

public record RefreshTokenResponse(
        String accessToken,
        String refreshToken
) {
}
