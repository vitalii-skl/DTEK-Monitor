package dev.vitalii.dtekmonitor.core.exception;

import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;
import lombok.Getter;

@Getter
public class NotificationChannelUnavailableException extends RuntimeException {

    private final NotificationChannelCode channelCode;


    public NotificationChannelUnavailableException(NotificationChannelCode channelCode) {
        super("Notification channel is unavailable");
        this.channelCode = channelCode;
    }
}
