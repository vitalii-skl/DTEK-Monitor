package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.NotificationPayload;
import dev.vitalii.dtekmonitor.core.entity.UserAddress;
import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static dev.vitalii.dtekmonitor.core.service.NotificationMessages.Key;
import static dev.vitalii.dtekmonitor.core.service.NotificationMessages.Param;

@RequiredArgsConstructor
@Component
public class ScheduleNotificationFormatter {

    private static final int DEFAULT_PRIORITY = 3;
    private static final int HOURS_PER_DAY = 24;
    private static final int SLOTS_PER_DAY = HOURS_PER_DAY * 2;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final NotificationMessages messages;


    @Nullable
    public NotificationPayload format(
            UserAddress address,
            Map<String, Set<LocalDate>> changedByGroup,
            Map<String, Map<LocalDate, Map<String, PowerStatus>>> incomingByGroup) {
        return format(address, changedByGroup, incomingByGroup, messages.defaultLocale());
    }

    @Nullable
    public NotificationPayload format(
            UserAddress address,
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
        final String title = singleGroup
                ? messages.render(Key.SCHEDULE_TITLE_SINGLE, locale, Map.of(Param.ADDRESS, addressTitle, Param.GROUP, matchedByGroup.keySet().iterator().next()))
                : messages.render(Key.SCHEDULE_TITLE_MULTIPLE, locale, Map.of(Param.ADDRESS, addressTitle));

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

        return new NotificationPayload(title, String.join("\n\n", sections), DEFAULT_PRIORITY);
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
        if (hours == null || hours.isEmpty()) {
            return List.of(messages.render(Key.SCHEDULE_DAY_UNAVAILABLE, locale));
        }

        final SlotState[] slots = new SlotState[SLOTS_PER_DAY];
        Arrays.fill(slots, SlotState.NONE);
        boolean hasKnownStatus = false;

        for (int hour = 0; hour < HOURS_PER_DAY; hour++) {
            final String key = String.format("%02d:00", hour);
            final PowerStatus rawStatus = hours.get(key);
            final PowerStatus status = rawStatus != null ? rawStatus : PowerStatus.UNKNOWN;

            if (status != PowerStatus.UNKNOWN) {
                hasKnownStatus = true;
            }

            final int firstHalf = hour * 2;
            final int secondHalf = firstHalf + 1;

            switch (status) {
                case OUTAGE -> {
                    slots[firstHalf] = SlotState.OUTAGE;
                    slots[secondHalf] = SlotState.OUTAGE;
                }
                case OUTAGE_FIRST_HALF -> slots[firstHalf] = SlotState.OUTAGE;
                case OUTAGE_SECOND_HALF -> slots[secondHalf] = SlotState.OUTAGE;
                case POSSIBLE_OUTAGE -> {
                    slots[firstHalf] = SlotState.POSSIBLE_OUTAGE;
                    slots[secondHalf] = SlotState.POSSIBLE_OUTAGE;
                }
                case POSSIBLE_OUTAGE_FIRST_HALF -> slots[firstHalf] = SlotState.POSSIBLE_OUTAGE;
                case POSSIBLE_OUTAGE_SECOND_HALF -> slots[secondHalf] = SlotState.POSSIBLE_OUTAGE;
                case AVAILABLE, UNKNOWN -> {
                }
            }
        }

        final List<String> intervals = mergeSlots(slots, locale);

        if (intervals.isEmpty()) {
            final Key key = hasKnownStatus ? Key.SCHEDULE_DAY_NO_OUTAGES : Key.SCHEDULE_DAY_UNAVAILABLE;

            return List.of(messages.render(key, locale));
        }

        return intervals;
    }

    private List<String> mergeSlots(SlotState[] slots, Locale locale) {
        final List<String> intervals = new ArrayList<>();

        SlotState active = SlotState.NONE;
        int start = 0;

        for (int i = 0; i <= slots.length; i++) {
            final SlotState current = i < slots.length ? slots[i] : SlotState.NONE;

            if (current != active) {
                if (active != SlotState.NONE) {
                    final Key key = active == SlotState.POSSIBLE_OUTAGE
                            ? Key.SCHEDULE_INTERVAL_POSSIBLE
                            : Key.SCHEDULE_INTERVAL;
                    intervals.add(messages.render(key, locale, Map.of(Param.START, formatSlot(start), Param.END, formatSlot(i))));
                }
                active = current;
                start = i;
            }
        }

        return intervals;
    }

    private static String formatSlot(int slotIndex) {
        final int totalMinutes = slotIndex * 30;

        return String.format("%02d:%02d", totalMinutes / 60, totalMinutes % 60);
    }

    static String formatAddress(UserAddress address) {
        final String streetLine = address.getStreet().getName() + ", " + address.getBuilding();

        if (address.getLabel() != null && !address.getLabel().isBlank()) {
            return address.getLabel() + " (" + streetLine + ")";
        }

        return streetLine;
    }

    private enum SlotState {
        NONE,
        OUTAGE,
        POSSIBLE_OUTAGE,
    }
}
