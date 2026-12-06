package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.cache.ScheduleCache;
import dev.vitalii.dtekmonitor.core.exception.InvalidGroupNameException;
import dev.vitalii.dtekmonitor.core.mapper.ScheduleSnapshotMapper;
import dev.vitalii.dtekmonitor.core.model.Day;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import dev.vitalii.dtekmonitor.core.util.DtekConstants;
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
    private final ScheduleSnapshotMapper scheduleSnapshotMapper;


    public Optional<Schedule> getActiveSchedule(String group) {
        return scheduleCache.getActiveSchedule()
                .or(this::loadSnapshotAndCacheModel)
                .filter(schedule -> schedule.publishedAt() != null)
                .map(this::filterActiveDays)
                .map(schedule -> filterByGroup(schedule, group));
    }

    private Optional<Schedule> loadSnapshotAndCacheModel() {
        final Optional<Schedule> schedule = scheduleSnapshotService.findLatest()
                .map(scheduleSnapshotMapper::toModel);

        schedule.ifPresent(scheduleCache::updateIfNewer);

        return schedule;
    }

    private Schedule filterActiveDays(Schedule schedule) {
        if (schedule.days() == null) {
            return schedule;
        }

        final LocalDate today = LocalDate.now(DtekConstants.KYIV_ZONE);

        final List<Day> activeDays = schedule.days()
                .stream()
                .filter(day -> isTodayOrFuture(day.date(), today))
                .toList();

        return new Schedule(schedule.publishedAt(), activeDays);
    }

    private Schedule filterByGroup(Schedule schedule, String group) {
        if (group == null) {
            return schedule;
        }

        final List<Day> daysWithGroup = schedule.days()
                .stream()
                .map(day -> {
                    final Day.Group pickedGroup = pickGroupFromDay(day, group);
                    return new Day(day.date(), List.of(pickedGroup));
                })
                .toList();

        return new Schedule(schedule.publishedAt(), daysWithGroup);
    }

    private Day.Group pickGroupFromDay(Day day, String groupName) {
        return day.groups()
                .stream()
                .filter(group -> groupName.equalsIgnoreCase(group.name()))
                .findFirst()
                .orElseThrow(() -> new InvalidGroupNameException(groupName, collectAvailableGroupNames(day)));
    }

    private List<String> collectAvailableGroupNames(Day day) {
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
