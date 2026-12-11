package dev.vitalii.dtekmonitor.core.exception;

import lombok.Getter;

@Getter
public class NotificationSubscriptionAlreadyExistsException extends RuntimeException {

    private final Long userAddressId;
    private final Long userNotificationChannelId;


    public NotificationSubscriptionAlreadyExistsException(Long userAddressId, Long userNotificationChannelId) {
        super("NotificationSubscription already exists.");
        this.userAddressId = userAddressId;
        this.userNotificationChannelId = userNotificationChannelId;
    }
}
