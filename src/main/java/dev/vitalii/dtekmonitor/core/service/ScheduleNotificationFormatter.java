package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.NotificationPayload.ScheduleData;
import dev.vitalii.dtekmonitor.core.entity.UserAddress;
import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import dev.vitalii.dtekmonitor.core.model.NotificationEventType;
import dev.vitalii.dtekmonitor.core.util.OutageIntervalCalculator;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static dev.vitalii.dtekmonitor.core.service.NotificationMessages.Key;
import static dev.vitalii.dtekmonitor.core.service.NotificationMessages.Param;

@RequiredArgsConstructor
@Component
public class ScheduleNotificationFormatter {

    private static final int DEFAULT_PRIORITY = 3;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final NotificationMessages messages;


    @Nullable
    public NotificationPayload format(
            UserAddress address,
            Instant publishedAt,
            NotificationEventType eventType,
            Map<String, Set<LocalDate>> changedByGroup,
            Map<String, Map<LocalDate, Map<String, PowerStatus>>> incomingByGroup) {
        return format(address, publishedAt, eventType, changedByGroup, incomingByGroup, messages.defaultLocale());
    }

    @Nullable
    public NotificationPayload format(
            UserAddress address,
            Instant publishedAt,
            NotificationEventType eventType,
            Map<String, Set<LocalDate>> changedByGroup,
            Map<String, Map<LocalDate, Map<String, PowerStatus>>> incomingByGroup,
            Locale locale) {
        final Map<String, Set<LocalDate>> matchedByGroup = new LinkedHashMap<>();

        for (String group : address.getGroups()) {
            final Set<LocalDate> dates = changedByGroup.get(group);

            if (dates != null && !dates.isEmpty()) {
                matchedByGroup.put(group, dates);
            }
        }

        if (matchedByGroup.isEmpty()) {
            return null;
        }

        final boolean singleGroup = matchedByGroup.size() == 1;
        final String addressTitle = formatAddress(address);
        final Key titleKey = resolveTitleKey(eventType, singleGroup);
        final Map<Param, String> titleParams = singleGroup
                ? Map.of(Param.ADDRESS, addressTitle, Param.GROUP, matchedByGroup.keySet().iterator().next())
                : Map.of(Param.ADDRESS, addressTitle);
        final String title = messages.render(titleKey, locale, titleParams);

        final List<String> sections = new ArrayList<>();

        for (Map.Entry<String, Set<LocalDate>> entry : matchedByGroup.entrySet()) {
            final String group = entry.getKey();
            final Map<LocalDate, Map<String, PowerStatus>> groupDays = incomingByGroup.getOrDefault(group, Map.of());

            if (singleGroup) {
                for (LocalDate date : entry.getValue()) {
                    sections.add(formatDaySection(date, groupDays.get(date), locale));
                }
            } else {
                sections.add(formatGroupSection(group, entry.getValue(), groupDays, locale));
            }
        }

        final ScheduleData card = singleGroup
                ? buildScheduleCard(publishedAt, matchedByGroup.entrySet().iterator().next(), incomingByGroup, locale)
                : null;

        return new NotificationPayload(title, String.join("\n\n", sections), DEFAULT_PRIORITY, card);
    }

    private static Key resolveTitleKey(NotificationEventType eventType, boolean singleGroup) {
        if (eventType == NotificationEventType.SCHEDULE_PUBLISHED) {
            return singleGroup
                    ? Key.SCHEDULE_PUBLISHED_TITLE_SINGLE
                    : Key.SCHEDULE_PUBLISHED_TITLE_MULTIPLE;
        }
        return singleGroup
                ? Key.SCHEDULE_TITLE_SINGLE
                : Key.SCHEDULE_TITLE_MULTIPLE;
    }

    @Nullable
    private static ScheduleData buildScheduleCard(
            Instant publishedAt,
            Map.Entry<String, Set<LocalDate>> groupEntry,
            Map<String, Map<LocalDate, Map<String, PowerStatus>>> incomingByGroup,
            Locale locale) {
        final String group = groupEntry.getKey();
        final Map<LocalDate, Map<String, PowerStatus>> groupDays = incomingByGroup.getOrDefault(group, Map.of());

        for (LocalDate date : groupEntry.getValue()) {
            final Map<String, PowerStatus> hours = groupDays.get(date);
            if (hours != null && !hours.isEmpty()) {
                return new ScheduleData(
                        publishedAt,
                        date,
                        group,
                        locale.toLanguageTag(),
                        hours
                );
            }
        }

        return null;
    }

    private String formatGroupSection(
            String group,
            Set<LocalDate> dates,
            Map<LocalDate, Map<String, PowerStatus>> groupDays,
            Locale locale) {
        final List<String> daySections = new ArrayList<>(dates.size());

        for (LocalDate date : dates) {
            daySections.add(formatDaySection(date, groupDays.get(date), locale));
        }

        final String header = messages.render(Key.SCHEDULE_GROUP_HEADER, locale, Map.of(Param.GROUP, group));

        return header + "\n" + String.join("\n", daySections);
    }

    private String formatDaySection(
            LocalDate date,
            @Nullable Map<String, PowerStatus> hours,
            Locale locale) {
        final StringBuilder section = new StringBuilder(
                messages.render(Key.SCHEDULE_DAY_HEADER, locale, Map.of(Param.DATE, DATE_FORMATTER.format(date)))
        );

        for (final String line : formatDayLines(hours, locale)) {
            section
                    .append("\n")
                    .append(messages.render(Key.SCHEDULE_DAY_LINE, locale, Map.of(Param.LINE, line)));
        }

        return section.toString();
    }

    private List<String> formatDayLines(@Nullable Map<String, PowerStatus> hours, Locale locale) {
        final OutageIntervalCalculator.Summary summary = OutageIntervalCalculator.calculate(hours);

        if (summary.intervals().isEmpty()) {
            final Key key = summary.hasKnownStatus()
                    ? Key.SCHEDULE_DAY_NO_OUTAGES
                    : Key.SCHEDULE_DAY_UNAVAILABLE;

            return List.of(messages.render(key, locale));
        }

        return summary.intervals()
                .stream()
                .map(interval -> formatInterval(interval, locale))
                .toList();
    }

    private String formatInterval(OutageIntervalCalculator.Interval interval, Locale locale) {
        final Key key = interval.type() == OutageIntervalCalculator.IntervalType.POSSIBLE_OUTAGE
                ? Key.SCHEDULE_INTERVAL_POSSIBLE
                : Key.SCHEDULE_INTERVAL;

        return messages.render(key, locale, Map.of(Param.START, interval.start(), Param.END, interval.end()));
    }

    static String formatAddress(UserAddress address) {
        final String streetLine = address.getStreet().getName() + ", " + address.getBuilding();

        if (address.getLabel() != null && !address.getLabel().isBlank()) {
            return address.getLabel() + " (" + streetLine + ")";
        }

        return streetLine;
    }
}
