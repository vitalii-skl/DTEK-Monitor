package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.UserAddress;
import dev.vitalii.dtekmonitor.core.model.OutageDetail;
import dev.vitalii.dtekmonitor.core.service.OutageChangeDetector.OutageChange;
import dev.vitalii.dtekmonitor.core.util.DtekConstants;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RequiredArgsConstructor
@Component
public class OutageNotificationFormatter {

    private static final int OUTAGE_PRIORITY = 4;
    private static final int CLEARED_PRIORITY = 3;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final NotificationMessages messages;


    public NotificationPayload format(UserAddress address, OutageChange change) {
        return format(address, change, messages.defaultLocale());
    }

    public NotificationPayload format(UserAddress address, OutageChange change, Locale locale) {
        final Map<String, String> titleValues = Map.of("address", ScheduleNotificationFormatter.formatAddress(address));

        return switch (change.kind()) {
            case DETECTED -> new NotificationPayload(
                    messages.render("outage.detected.title", locale, titleValues),
                    formatActiveBody(change, locale),
                    OUTAGE_PRIORITY
            );
            case UPDATED -> new NotificationPayload(
                    messages.render("outage.updated.title", locale, titleValues),
                    formatActiveBody(change, locale),
                    OUTAGE_PRIORITY
            );
            case CLEARED -> new NotificationPayload(
                    messages.render("outage.cleared.title", locale, titleValues),
                    messages.render("outage.cleared.body", locale),
                    CLEARED_PRIORITY
            );
        };
    }

    private String formatActiveBody(OutageChange change, Locale locale) {
        final OutageDetail current = change.current();

        if (current == null) {
            return fallbackActiveBody(change.kind(), locale);
        }

        final List<String> lines = new ArrayList<>();

        if (current.description() != null && !current.description().isBlank()) {
            lines.add(current.description());
        }

        if (current.startedAt() != null) {
            lines.add(messages.render("outage.started", locale, Map.of("time", formatInstant(current.startedAt()))));
        }

        final String estimatedEndLine = formatEstimatedEnd(change, current, locale);

        if (estimatedEndLine != null) {
            lines.add(estimatedEndLine);
        }

        if (lines.isEmpty()) {
            return fallbackActiveBody(change.kind(), locale);
        }

        return String.join("\n", lines);
    }

    private String fallbackActiveBody(OutageChange.Kind kind, Locale locale) {
        final String key = kind == OutageChange.Kind.UPDATED
                ? "outage.updated.fallback"
                : "outage.detected.fallback";

        return messages.render(key, locale);
    }

    @Nullable
    private String formatEstimatedEnd(OutageChange change, OutageDetail current, Locale locale) {
        final Instant currentEnd = current.estimatedEndAt();

        if (change.kind() != OutageChange.Kind.UPDATED) {
            return currentEnd != null
                    ? messages.render("outage.estimated-end", locale, Map.of("current", formatInstant(currentEnd)))
                    : null;
        }

        final Instant previousEnd = change.previous() != null ? change.previous().estimatedEndAt() : null;

        if (Objects.equals(previousEnd, currentEnd)) {
            return currentEnd != null
                    ? messages.render("outage.estimated-end", locale, Map.of("current", formatInstant(currentEnd)))
                    : null;
        }

        if (currentEnd != null && previousEnd != null) {
            return messages.render(
                    "outage.estimated-end.changed",
                    locale,
                    Map.of("current", formatInstant(currentEnd), "previous", formatInstant(previousEnd))
            );
        }

        if (currentEnd != null) {
            return messages.render("outage.estimated-end", locale, Map.of("current", formatInstant(currentEnd)));
        }

        return messages.render("outage.estimated-end.unknown", locale, Map.of("previous", formatInstant(previousEnd)));
    }

    private static String formatInstant(Instant instant) {
        return DATE_TIME_FORMATTER.format(instant.atZone(DtekConstants.KYIV_ZONE));
    }
}
