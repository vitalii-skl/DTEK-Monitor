package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.exception.InvalidGroupNameException;
import dev.vitalii.dtekscraper.core.model.Day;
import dev.vitalii.dtekscraper.core.model.Schedule;
import dev.vitalii.dtekscraper.core.util.DtekConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class ScheduleService {

    private final ScheduleSnapshotService scheduleSnapshotService;
    private final ScheduleCache scheduleCache;


    public Optional<Schedule> getActiveSchedule(String group) {
        return scheduleCache.getActiveSchedule()
                .or(this::loadAndCacheSnapshot)
                .filter(schedule -> schedule.publishedAt() != null)
                .map(this::filterActiveDays)
                .map(schedule -> filterByGroup(schedule, group));
    }

    private Optional<Schedule> loadAndCacheSnapshot() {
        final Optional<Schedule> schedule = scheduleSnapshotService.findLatest()
                .map(s -> new Schedule(s.getPublishedAt(), s.getDays()));

        schedule.ifPresent(scheduleCache::updateIfNewer);

        return schedule;
    }

    private Schedule filterActiveDays(Schedule response) {
        if (response.days() == null) {
            return response;
        }

        final LocalDate today = LocalDate.now(DtekConstants.KYIV_ZONE);
        final List<Day> activeDays = response.days()
                .stream()
                .filter(day -> isTodayOrFuture(day.date(), today))
                .toList();

        return new Schedule(response.publishedAt(), activeDays);
    }

    private Schedule filterByGroup(Schedule response, String group) {
        if (group == null) {
            return response;
        }

        final List<Day> daysWithGroup = response.days()
                .stream()
                .map(day -> new Day(day.date(), List.of(findGroup(day, group))))
                .toList();

        return new Schedule(response.publishedAt(), daysWithGroup);
    }

    private Day.Group findGroup(Day day, String groupName) {
        return day.groups()
                .stream()
                .filter(group -> groupName.equalsIgnoreCase(group.name()))
                .findFirst()
                .orElseThrow(() -> new InvalidGroupNameException(groupName, collectAvailableGroups(day)));
    }

    private List<String> collectAvailableGroups(Day day) {
        return day.groups()
                .stream()
                .map(Day.Group::name)
                .toList();
    }

    private boolean isTodayOrFuture(LocalDate targetDate, LocalDate referenceDate) {
        return targetDate != null
                && referenceDate != null
                && (targetDate.isEqual(referenceDate) || targetDate.isAfter(referenceDate));    // !targetDate.isBefore(referenceDate)
    }
}
