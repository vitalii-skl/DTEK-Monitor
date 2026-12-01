package dev.vitalii.dtekscraper.security;

import dev.vitalii.dtekscraper.web.dto.response.AuthResponse;

public record AuthTokens(
        String accessToken,
        long expiresIn,
        String refreshToken
) {
    public AuthResponse toResponse() {
        return new AuthResponse(accessToken, expiresIn);
    }
}
