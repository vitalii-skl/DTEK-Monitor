package dev.vitalii.dtekscraper.core.model;

import java.time.Instant;
import java.util.List;

public record Schedule(
        Instant publishedAt,
        List<Day> days
) {
}
