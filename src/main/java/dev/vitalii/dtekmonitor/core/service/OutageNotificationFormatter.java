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

import static dev.vitalii.dtekmonitor.core.service.NotificationMessages.Key;
import static dev.vitalii.dtekmonitor.core.service.NotificationMessages.Param;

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
        final Map<Param, String> titleValues = Map.of(Param.ADDRESS, ScheduleNotificationFormatter.formatAddress(address));

        return switch (change.kind()) {
            case DETECTED -> new NotificationPayload(
                    messages.render(Key.OUTAGE_DETECTED_TITLE, locale, titleValues),
                    formatActiveBody(change, locale),
                    OUTAGE_PRIORITY
            );
            case UPDATED -> new NotificationPayload(
                    messages.render(Key.OUTAGE_UPDATED_TITLE, locale, titleValues),
                    formatActiveBody(change, locale),
                    OUTAGE_PRIORITY
            );
            case CLEARED -> new NotificationPayload(
                    messages.render(Key.OUTAGE_CLEARED_TITLE, locale, titleValues),
                    messages.render(Key.OUTAGE_CLEARED_BODY, locale),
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
            lines.add(messages.render(Key.OUTAGE_STARTED, locale, Map.of(Param.TIME, formatInstant(current.startedAt()))));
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
        final Key key = kind == OutageChange.Kind.UPDATED
                ? Key.OUTAGE_UPDATED_FALLBACK
                : Key.OUTAGE_DETECTED_FALLBACK;

        return messages.render(key, locale);
    }

    @Nullable
    private String formatEstimatedEnd(OutageChange change, OutageDetail current, Locale locale) {
        final Instant currentEnd = current.estimatedEndAt();

        if (change.kind() != OutageChange.Kind.UPDATED) {
            return currentEnd != null
                    ? messages.render(Key.OUTAGE_ESTIMATED_END, locale, Map.of(Param.CURRENT, formatInstant(currentEnd)))
                    : null;
        }

        final Instant previousEnd = change.previous() != null ? change.previous().estimatedEndAt() : null;

        if (Objects.equals(previousEnd, currentEnd)) {
            return currentEnd != null
                    ? messages.render(Key.OUTAGE_ESTIMATED_END, locale, Map.of(Param.CURRENT, formatInstant(currentEnd)))
                    : null;
        }

        if (currentEnd != null && previousEnd != null) {
            return messages.render(
                    Key.OUTAGE_ESTIMATED_END_CHANGED,
                    locale,
                    Map.of(Param.CURRENT, formatInstant(currentEnd), Param.PREVIOUS, formatInstant(previousEnd))
            );
        }

        if (currentEnd != null) {
            return messages.render(Key.OUTAGE_ESTIMATED_END, locale, Map.of(Param.CURRENT, formatInstant(currentEnd)));
        }

        return messages.render(Key.OUTAGE_ESTIMATED_END_UNKNOWN, locale, Map.of(Param.PREVIOUS, formatInstant(previousEnd)));
    }

    private static String formatInstant(Instant instant) {
        return DATE_TIME_FORMATTER.format(instant.atZone(DtekConstants.KYIV_ZONE));
    }
}
