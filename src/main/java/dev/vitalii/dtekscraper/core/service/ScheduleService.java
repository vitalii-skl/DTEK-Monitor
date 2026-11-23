package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.util.DtekConstants;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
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


    public Optional<OutageScheduleResponse> schedules() {
        return scheduleCache.getActiveSchedule()
                .or(this::loadAndCacheSnapshot)
                .filter(response -> response.publishedAt() != null)
                .map(this::filterActiveDays);
    }

    private Optional<OutageScheduleResponse> loadAndCacheSnapshot() {
        final Optional<OutageScheduleResponse> snapshot = scheduleSnapshotService.findLatestSnapshot();

        snapshot.ifPresent(scheduleCache::updateIfNewer);

        return snapshot;
    }

    private OutageScheduleResponse filterActiveDays(OutageScheduleResponse response) {
        if (response.days() == null) {
            return response;
        }

        final LocalDate today = LocalDate.now(DtekConstants.KYIV_ZONE);
        final List<OutageScheduleResponse.DailyScheduleDto> activeDays = response.days()
                .stream()
                .filter(day -> isTodayOrFuture(day.date(), today))
                .toList();

        return new OutageScheduleResponse(response.publishedAt(), activeDays);
    }

    private boolean isTodayOrFuture(LocalDate targetDate, LocalDate referenceDate) {
        return targetDate != null
                && referenceDate != null
                && (targetDate.isEqual(referenceDate) || targetDate.isAfter(referenceDate));    // !targetDate.isBefore(referenceDate)
    }
}
