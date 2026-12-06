package dev.vitalii.dtekmonitor.core.model;

import dev.vitalii.dtekmonitor.core.enums.PowerStatus;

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
