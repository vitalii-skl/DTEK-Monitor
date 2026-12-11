package dev.vitalii.dtekmonitor.core.exception;

import java.io.Serializable;

public class NotificationSubscriptionNotFoundException extends NotFoundException {

    public NotificationSubscriptionNotFoundException(Serializable notificationSubscriptionId) {
        super("NotificationSubscription", "ID", notificationSubscriptionId);
    }
}
