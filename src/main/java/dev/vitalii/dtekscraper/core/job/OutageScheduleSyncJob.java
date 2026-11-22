package dev.vitalii.dtekscraper.core.job;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.service.ScheduleService;
import dev.vitalii.dtekscraper.core.service.ScheduleSnapshotService;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component
public class OutageScheduleSyncJob {

    private final ScheduleService scheduleService;
    private final ScheduleCache scheduleCache;
    private final ScheduleSnapshotService scheduleSnapshotService;


    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        // Warm in-memory cache instantly from database
        scheduleSnapshotService.findLatestSnapshot().ifPresent(snapshot -> {
            scheduleCache.updateIfNewer(snapshot);
            log.info("Warmed cache from Database snapshot: publishedAt={}", snapshot.publishedAt());
        });

        // Perform live check against DTEK
        syncLatestSchedule();
    }

    @Scheduled(cron = "0 */15 * * * *")
    public void syncLatestSchedule() {
        try {
            final OutageScheduleResponse response = scheduleService.schedules(scheduleCache.getLastPublishedAt());

            if (isEmptySchedule(response)) {
                log.info("Received empty schedule payload from DTEK; keeping existing cache.");
                return;
            }

            if (scheduleCache.isNewer(response)) {
                scheduleSnapshotService.saveSnapshot(response);
                scheduleCache.updateIfNewer(response);
                log.info("Persisted and cached new DTEK schedule: publishedAt={}", response.publishedAt());
            } else {
                log.info("DTEK schedule unchanged: publishedAt={}", response.publishedAt());
            }
        } catch (Exception e) {
            log.error("Failed to sync DTEK schedule", e);
        }
    }

    private boolean isEmptySchedule(OutageScheduleResponse response) {
        return response == null
                || response.publishedAt() == null
                || response.days() == null
                || response.days().isEmpty();
    }
}
