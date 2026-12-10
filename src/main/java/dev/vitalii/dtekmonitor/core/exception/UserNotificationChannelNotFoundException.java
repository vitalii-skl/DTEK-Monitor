package dev.vitalii.dtekmonitor.core.exception;

import java.io.Serializable;

public class UserNotificationChannelNotFoundException extends NotFoundException {

    public UserNotificationChannelNotFoundException(Serializable resourceIdValue) {
        super("UserNotificationChannel", "ID", resourceIdValue);
    }
}
