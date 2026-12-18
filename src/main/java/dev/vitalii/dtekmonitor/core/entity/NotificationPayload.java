package dev.vitalii.dtekmonitor.core.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NotificationPayload(
        String title,
        String body,
        int priority,
        @Nullable ScheduleData scheduleData
) {
    public NotificationPayload(String title, String body, int priority) {
        this(title, body, priority, null);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ScheduleData(
            Instant publishedAt,
            LocalDate date,
            String group,
            String locale,
            Map<String, PowerStatus> hours
    ) {
    }
}
