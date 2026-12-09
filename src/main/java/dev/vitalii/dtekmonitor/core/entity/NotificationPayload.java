package dev.vitalii.dtekmonitor.core.entity;

public record NotificationPayload(
        String title,
        String body,
        int priority
) {
}
