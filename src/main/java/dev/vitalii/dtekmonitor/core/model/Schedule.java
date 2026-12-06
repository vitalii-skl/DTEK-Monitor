package dev.vitalii.dtekmonitor.core.model;

import java.time.Instant;
import java.util.List;

public record Schedule(
        Instant publishedAt,
        List<Day> days
) {
}
