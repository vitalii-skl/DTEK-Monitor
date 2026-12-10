package dev.vitalii.dtekmonitor.core.exception;

import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;

public class NotificationChannelUnavailableException extends RuntimeException {

    public NotificationChannelUnavailableException(NotificationChannelCode code) {
        super(code.name());
    }
}
