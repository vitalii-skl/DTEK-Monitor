package dev.vitalii.dtekmonitor.core.entity;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = NotificationChannelConfig.Ntfy.class, name = "NTFY"),
        @JsonSubTypes.Type(value = NotificationChannelConfig.Telegram.class, name = "TELEGRAM"),
})
public sealed interface NotificationChannelConfig {

    NotificationChannelCode code();

    record Ntfy(String topicUrl, String token) implements NotificationChannelConfig {
        @Override
        public NotificationChannelCode code() {
            return NotificationChannelCode.NTFY;
        }
    }

    record Telegram(String chatId) implements NotificationChannelConfig {
        @Override
        public NotificationChannelCode code() {
            return NotificationChannelCode.TELEGRAM;
        }
    }
}
