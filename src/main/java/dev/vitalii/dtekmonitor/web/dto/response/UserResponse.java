package dev.vitalii.dtekmonitor.web.dto.response;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String name,
        Instant createdAt,
        Instant updatedAt,
        boolean active
) {
}
