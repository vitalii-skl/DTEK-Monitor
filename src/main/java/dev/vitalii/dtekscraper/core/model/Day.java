package dev.vitalii.dtekscraper.core.model;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record Day(
        LocalDate date,
        List<Group> groups
) {
    public record Group(
            String name,
            Map<String, PowerStatus> hours
    ) {
    }
}
