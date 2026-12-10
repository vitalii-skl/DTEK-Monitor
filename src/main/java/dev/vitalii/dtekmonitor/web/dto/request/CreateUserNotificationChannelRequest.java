package dev.vitalii.dtekmonitor.web.dto.request;

import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CreateUserNotificationChannelRequest(
        @NotNull @Valid NotificationChannelConfig config
) {
}
