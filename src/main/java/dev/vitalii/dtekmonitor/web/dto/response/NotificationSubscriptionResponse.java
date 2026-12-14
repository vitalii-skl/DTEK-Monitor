package dev.vitalii.dtekmonitor.web.dto.response;

import java.time.Instant;

public record NotificationSubscriptionResponse(
        Long id,
        Long userAddressId,
        Long userNotificationChannelId,
        boolean enabled,
        String label,
        Instant createdAt,
        Instant updatedAt
) {
}
