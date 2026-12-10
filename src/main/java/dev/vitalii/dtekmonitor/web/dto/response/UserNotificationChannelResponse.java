package dev.vitalii.dtekmonitor.web.dto.response;

import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;

import java.time.Instant;

public record UserNotificationChannelResponse(
        Long id,
        NotificationChannelCode channelCode,
        String channelName,
        String label,
        ConfigView config,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
    public sealed interface ConfigView {
        record Ntfy(String topicUrl, boolean hasToken) implements ConfigView {
        }

        record Telegram(String chatId) implements ConfigView {
        }
    }
}
