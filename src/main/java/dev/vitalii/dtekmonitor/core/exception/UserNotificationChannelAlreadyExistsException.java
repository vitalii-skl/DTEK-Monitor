package dev.vitalii.dtekmonitor.core.exception;

import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;

public class UserNotificationChannelAlreadyExistsException extends RuntimeException {

    public UserNotificationChannelAlreadyExistsException(NotificationChannelCode channelCode, String destinationKey) {
        super("UserNotificationChannel for '%s' with destination '%s' already exists.".formatted(channelCode, destinationKey));
    }
}
