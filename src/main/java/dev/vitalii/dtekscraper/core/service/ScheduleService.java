package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.exception.InvalidGroupNameException;
import dev.vitalii.dtekscraper.core.util.DtekConstants;
import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;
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


    public Optional<ScheduleResponse> schedules(String group) {
        return scheduleCache.getActiveSchedule()
                .or(this::loadAndCacheSnapshot)
                .filter(response -> response.publishedAt() != null)
                .map(this::filterActiveDays)
                .map(response -> filterByGroup(response, group));
    }

    private Optional<ScheduleResponse> loadAndCacheSnapshot() {
        final Optional<ScheduleResponse> snapshot = scheduleSnapshotService.findLatestSnapshot();

        snapshot.ifPresent(scheduleCache::updateIfNewer);

        return snapshot;
    }

    private ScheduleResponse filterActiveDays(ScheduleResponse response) {
        if (response.days() == null) {
            return response;
        }

        final LocalDate today = LocalDate.now(DtekConstants.KYIV_ZONE);
        final List<ScheduleResponse.Day> activeDays = response.days()
                .stream()
                .filter(day -> isTodayOrFuture(day.date(), today))
                .toList();

        return new ScheduleResponse(response.publishedAt(), activeDays);
    }

    private ScheduleResponse filterByGroup(ScheduleResponse response, String group) {
        if (group == null) {
            return response;
        }

        final List<ScheduleResponse.Day> daysWithGroup = response.days()
                .stream()
                .map(day -> new ScheduleResponse.Day(day.date(), List.of(findGroup(day, group))))
                .toList();

        return new ScheduleResponse(response.publishedAt(), daysWithGroup);
    }

    private ScheduleResponse.Group findGroup(ScheduleResponse.Day day, String groupName) {
        return day.groups()
                .stream()
                .filter(group -> groupName.equalsIgnoreCase(group.name()))
                .findFirst()
                .orElseThrow(() -> new InvalidGroupNameException(groupName, collectAvailableGroups(day)));
    }

    private List<String> collectAvailableGroups(ScheduleResponse.Day day) {
        return day.groups()
                .stream()
                .map(ScheduleResponse.Group::name)
                .toList();
    }

    private boolean isTodayOrFuture(LocalDate targetDate, LocalDate referenceDate) {
        return targetDate != null
                && referenceDate != null
                && (targetDate.isEqual(referenceDate) || targetDate.isAfter(referenceDate));    // !targetDate.isBefore(referenceDate)
    }
}
