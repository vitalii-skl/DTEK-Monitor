package dev.vitalii.dtekmonitor.web.dto.response;

import java.time.Instant;

public record OutageDetailDto(
        String description,
        Instant startedAt,
        Instant estimatedEndAt
) {
}
