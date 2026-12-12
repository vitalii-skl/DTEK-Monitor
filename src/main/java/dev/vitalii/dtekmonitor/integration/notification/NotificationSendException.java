package dev.vitalii.dtekmonitor.integration.notification;

import lombok.Getter;

@Getter
public class NotificationSendException extends RuntimeException {

    private final boolean retryable;


    public NotificationSendException(boolean retryable, String message) {
        super(message);
        this.retryable = retryable;
    }

    public NotificationSendException(boolean retryable, String message, Throwable cause) {
        super(message, cause);
        this.retryable = retryable;
    }
}
