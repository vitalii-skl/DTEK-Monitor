package dev.vitalii.dtekmonitor.core.model;

import java.time.Instant;

public record OutageDetail(
        String description,
        Instant startedAt,
        Instant estimatedEndAt
) {
}
