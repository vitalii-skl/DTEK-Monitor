package dev.vitalii.dtekscraper.core.job;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.service.ScheduleService;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component
public class OutageScheduleSyncJob {

    private final ScheduleService scheduleService;
    private final ScheduleCache scheduleCache;


    @Scheduled(cron = "0 */15 * * * *")
    public void syncLatestSchedule() {
        try {
            final OutageScheduleResponse response = scheduleService.schedules(scheduleCache.getLastUpdatedAt());

            if (isEmptySchedule(response)) {
                log.info("Received empty schedule payload from DTEK; keeping existing cache.");
                return;
            }

            if (scheduleCache.isNewer(response)) {
                // todo: there will be persisting to PostgreSQL (right after checking cache and before updating cache)
                scheduleCache.updateIfNewer(response);
                log.info("Cached new DTEK schedule: updatedAt={}", response.updatedAt());
            } else {
                log.info("DTEK schedule unchanged: updatedAt={}", response.updatedAt());
            }
        } catch (Exception e) {
            log.error("Failed to sync DTEK schedule", e);
        }
    }

    private boolean isEmptySchedule(OutageScheduleResponse response) {
        return response == null
                || response.updatedAt() == null
                || response.days() == null
                || response.days().isEmpty();
    }
}
