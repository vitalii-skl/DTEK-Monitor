package dev.vitalii.dtekscraper.web.dto.response;

public record AuthResponse(
        String accessToken,
        long expiresIn
) {
}
