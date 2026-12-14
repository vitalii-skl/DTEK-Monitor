package dev.vitalii.dtekmonitor.web.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateNotificationSubscriptionRequest(
        @NotNull Long userAddressId,
        @NotNull Long userNotificationChannelId,
        @Size(max = 255) String label
) {
}
