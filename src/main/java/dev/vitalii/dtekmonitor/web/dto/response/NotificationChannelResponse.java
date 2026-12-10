package dev.vitalii.dtekmonitor.web.dto.response;

import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;

public record NotificationChannelResponse(
        Long id,
        NotificationChannelCode code,
        String name
) {
}
