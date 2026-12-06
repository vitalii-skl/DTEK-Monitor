package dev.vitalii.dtekmonitor.web.dto.response;

public record AuthResponse(
        String accessToken,
        long expiresIn
) {
}
