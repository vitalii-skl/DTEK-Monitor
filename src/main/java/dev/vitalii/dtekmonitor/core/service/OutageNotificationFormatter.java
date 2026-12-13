package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.UserAddress;
import dev.vitalii.dtekmonitor.core.model.OutageDetail;
import dev.vitalii.dtekmonitor.core.util.DtekConstants;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class OutageNotificationFormatter {

    private static final int OUTAGE_PRIORITY = 4;
    private static final int CLEARED_PRIORITY = 3;
    private static final String ESTIMATED_RESTORATION = "Estimated restoration";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");


    public NotificationPayload format(UserAddress address, OutageChangeDetector.OutageChange change) {
        final String addressTitle = ScheduleNotificationFormatter.formatAddress(address);

        return switch (change.kind()) {
            case DETECTED -> new NotificationPayload(
                    "Outage reported: " + addressTitle,
                    formatActiveBody(change),
                    OUTAGE_PRIORITY
            );
            case UPDATED -> new NotificationPayload(
                    "Outage updated: " + addressTitle,
                    formatActiveBody(change),
                    OUTAGE_PRIORITY
            );
            case CLEARED -> new NotificationPayload(
                    "Outage cleared: " + addressTitle,
                    "The active outage message has been cleared.",
                    CLEARED_PRIORITY
            );
        };
    }

    private static String formatActiveBody(OutageChangeDetector.OutageChange change) {
        final OutageDetail current = change.current();

        if (current == null) {
            return "An active outage was reported.";
        }

        final List<String> lines = new ArrayList<>();

        if (current.description() != null && !current.description().isBlank()) {
            lines.add(current.description());
        }

        if (current.startedAt() != null) {
            lines.add("Started: " + formatInstant(current.startedAt()));
        }

        final String estimatedEndLine = formatEstimatedEnd(change, current);

        if (estimatedEndLine != null) {
            lines.add(estimatedEndLine);
        }

        if (lines.isEmpty()) {
            return change.kind() == OutageChangeDetector.OutageChange.Kind.UPDATED
                    ? "Active outage details were updated."
                    : "An active outage was reported.";
        }

        return String.join("\n", lines);
    }

    @Nullable
    private static String formatEstimatedEnd(OutageChangeDetector.OutageChange change, OutageDetail current) {
        final Instant currentEnd = current.estimatedEndAt();

        if (change.kind() != OutageChangeDetector.OutageChange.Kind.UPDATED) {
            return currentEnd != null ? ESTIMATED_RESTORATION + ": " + formatInstant(currentEnd) : null;
        }

        final Instant previousEnd = change.previous() != null ? change.previous().estimatedEndAt() : null;

        if (Objects.equals(previousEnd, currentEnd)) {
            return currentEnd != null ? ESTIMATED_RESTORATION + ": " + formatInstant(currentEnd) : null;
        }

        if (currentEnd != null && previousEnd != null) {
            return ESTIMATED_RESTORATION + ": " + formatInstant(currentEnd) + " (was " + formatInstant(previousEnd) + ")";
        }

        if (currentEnd != null) {
            return ESTIMATED_RESTORATION + ": " + formatInstant(currentEnd);
        }

        return ESTIMATED_RESTORATION + ": unknown (was " + formatInstant(previousEnd) + ")";
    }

    private static String formatInstant(Instant instant) {
        return DATE_TIME_FORMATTER.format(instant.atZone(DtekConstants.KYIV_ZONE));
    }
}
