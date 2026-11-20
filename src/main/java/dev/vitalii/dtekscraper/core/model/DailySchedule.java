package dev.vitalii.dtekscraper.core.model;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record DailySchedule(
        LocalDate date,
        List<GroupSchedule> groups
) {
    public record GroupSchedule(
            String name,
            Map<String, PowerStatus> schedule
    ) {
    }
}
