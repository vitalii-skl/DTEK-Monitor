package dev.vitalii.dtekmonitor.security;

import dev.vitalii.dtekmonitor.web.dto.response.AuthResponse;

public record AuthTokens(
        String accessToken,
        long expiresIn,
        String refreshToken
) {
    public AuthResponse toResponse() {
        return new AuthResponse(accessToken, expiresIn);
    }
}
