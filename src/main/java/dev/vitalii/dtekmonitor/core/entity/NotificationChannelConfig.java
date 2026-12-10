package dev.vitalii.dtekmonitor.core.entity;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;
import jakarta.validation.constraints.NotBlank;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = NotificationChannelConfig.Ntfy.class, name = "NTFY"),
        @JsonSubTypes.Type(value = NotificationChannelConfig.Telegram.class, name = "TELEGRAM"),
})
public sealed interface NotificationChannelConfig {

    NotificationChannelCode channelCode();

    String destinationKey();

    private static String normalize(String value) {
        return (value == null || value.isBlank())
                ? null
                : value.trim();
    }

    record Ntfy(
            @NotBlank String topicUrl,
            String token
    ) implements NotificationChannelConfig {

        public Ntfy {
            topicUrl = normalize(topicUrl);
            token = normalize(token);
        }

        @Override
        public NotificationChannelCode channelCode() {
            return NotificationChannelCode.NTFY;
        }

        @Override
        public String destinationKey() {
            return topicUrl;
        }
    }

    record Telegram(
            @NotBlank String chatId
    ) implements NotificationChannelConfig {

        public Telegram {
            chatId = normalize(chatId);
        }

        @Override
        public NotificationChannelCode channelCode() {
            return NotificationChannelCode.TELEGRAM;
        }

        @Override
        public String destinationKey() {
            return chatId;
        }
    }
}
