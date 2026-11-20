package dev.vitalii.dtekscraper.web.dto.response;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record OutageScheduleResponse(
        Instant publishedAt,
        List<DailyScheduleDto> days
) {
    public record DailyScheduleDto(
            LocalDate date,
            List<GroupScheduleDto> groups
    ) {
    }

    public record GroupScheduleDto(
            String name,
            Map<String, PowerStatus> schedule
    ) {
    }
}
