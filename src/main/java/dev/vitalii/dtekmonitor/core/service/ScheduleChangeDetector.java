package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import dev.vitalii.dtekmonitor.core.model.Day;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

@Component
public class ScheduleChangeDetector {

    public Map<String, Set<LocalDate>> findChangedDatesByGroup(Schedule previous, Schedule incoming) {
        final Map<String, Map<LocalDate, Map<String, PowerStatus>>> previousByGroup = indexByGroup(previous);
        final Map<String, Map<LocalDate, Map<String, PowerStatus>>> incomingByGroup = indexByGroup(incoming);

        final Map<String, Set<LocalDate>> changedByGroup = new LinkedHashMap<>();

        for (Map.Entry<String, Map<LocalDate, Map<String, PowerStatus>>> groupEntry : incomingByGroup.entrySet()) {
            final String groupName = groupEntry.getKey();
            final Map<LocalDate, Map<String, PowerStatus>> incomingDays = groupEntry.getValue();
            final Map<LocalDate, Map<String, PowerStatus>> previousDays = previousByGroup.getOrDefault(groupName, Map.of());

            for (Map.Entry<LocalDate, Map<String, PowerStatus>> dayEntry : incomingDays.entrySet()) {
                final LocalDate date = dayEntry.getKey();
                final Map<String, PowerStatus> incomingHours = dayEntry.getValue();
                final Map<String, PowerStatus> previousHours = previousDays.get(date);

                if (!Objects.equals(previousHours, incomingHours)) {
                    changedByGroup
                            .computeIfAbsent(groupName, ignored -> new TreeSet<>())
                            .add(date);
                }
            }
        }

        return changedByGroup;
    }

    private static Map<String, Map<LocalDate, Map<String, PowerStatus>>> indexByGroup(Schedule schedule) {
        final Map<String, Map<LocalDate, Map<String, PowerStatus>>> result = new LinkedHashMap<>();

        if (schedule == null || schedule.days() == null) {
            return result;
        }

        for (Day day : schedule.days()) {
            if (day == null || day.date() == null || day.groups() == null) {
                continue;
            }

            for (Day.Group group : day.groups()) {
                if (group == null || group.name() == null) {
                    continue;
                }

                result.computeIfAbsent(group.name(), ignored -> new LinkedHashMap<>())
                        .put(day.date(), group.hours() != null ? group.hours() : Map.of());
            }
        }

        return result;
    }
}
