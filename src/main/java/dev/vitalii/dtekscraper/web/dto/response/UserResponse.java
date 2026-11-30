package dev.vitalii.dtekscraper.web.dto.response;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String name,
        Instant createdAt,
        boolean active
) {
}
