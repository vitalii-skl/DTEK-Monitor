package dev.vitalii.dtekmonitor.web.dto.response;

import java.time.Instant;

public record TelegramLinkResponse(
        String url,
        Instant expiresAt
) {
}
