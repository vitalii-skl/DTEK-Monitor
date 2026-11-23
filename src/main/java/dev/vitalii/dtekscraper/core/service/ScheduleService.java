package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.util.DtekConstants;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@Service
public class ScheduleService {

    private final ScheduleSnapshotService scheduleSnapshotService;
    private final ScheduleCache scheduleCache;


    public OutageScheduleResponse schedules() {
        OutageScheduleResponse response = scheduleCache.getActiveSchedule();

        if (response == null) {
            response = scheduleSnapshotService.findLatestSnapshot().orElse(null);

            if (response != null) {
                scheduleCache.updateIfNewer(response);
            }
        }

        if (response == null || response.publishedAt() == null) {
            return null;
        }

        final LocalDate today = LocalDate.now(DtekConstants.KYIV_ZONE);
        final List<OutageScheduleResponse.DailyScheduleDto> activeDays = response.days()
                .stream()
                .filter(day -> day.date().isEqual(today) || day.date().isAfter(today))
                .toList();

        return new OutageScheduleResponse(response.publishedAt(), activeDays);
    }
}
