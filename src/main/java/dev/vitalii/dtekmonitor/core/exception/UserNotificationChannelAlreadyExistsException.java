package dev.vitalii.dtekmonitor.core.exception;

import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;
import lombok.Getter;

@Getter
public class UserNotificationChannelAlreadyExistsException extends RuntimeException {

    private final NotificationChannelCode channelCode;
    private final String destinationKey;


    public UserNotificationChannelAlreadyExistsException(NotificationChannelCode channelCode, String destinationKey) {
        super("UserNotificationChannel already exists.");
        this.channelCode = channelCode;
        this.destinationKey = destinationKey;
    }
}
