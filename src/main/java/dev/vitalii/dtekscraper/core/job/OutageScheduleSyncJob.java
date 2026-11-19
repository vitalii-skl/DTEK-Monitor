package dev.vitalii.dtekscraper.core.job;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.service.ScheduleService;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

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

            final Instant updatedAt = response.updatedAt();

            if (updatedAt == null || response.days() == null || response.days().isEmpty()) {
                log.info("Received empty schedule payload from DTEK; keeping existing cache.");
                return;
            }

            final Instant lastSeen = scheduleCache.getLastUpdatedAt();
            final boolean isNewer = lastSeen == null || updatedAt.isAfter(lastSeen);

            if (isNewer) {
                // todo: Persist

                scheduleCache.updateIfNewer(updatedAt);
                log.info("Cached new DTEK schedule (updatedAt={})", updatedAt);
            } else {
                log.info("DTEK schedule unchanged (updatedAt={})", updatedAt);
            }
        } catch (Exception e) {
            log.error("Failed to sync DTEK schedule", e);
        }
    }
}
