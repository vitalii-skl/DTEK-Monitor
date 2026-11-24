package dev.vitalii.dtekscraper.web.dto.response;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ScheduleResponse(
        Instant publishedAt,
        List<Day> days
) {
    public record Day(
            LocalDate date,
            List<Group> groups
    ) {
    }

    public record Group(
            String name,
            Map<String, PowerStatus> hours
    ) {
    }
}
