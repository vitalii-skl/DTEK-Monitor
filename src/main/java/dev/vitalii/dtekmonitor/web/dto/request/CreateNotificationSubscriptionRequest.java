package dev.vitalii.dtekmonitor.web.dto.request;

import jakarta.validation.constraints.NotNull;

public record CreateNotificationSubscriptionRequest(
        @NotNull Long userAddressId,
        @NotNull Long userNotificationChannelId
) {
}
