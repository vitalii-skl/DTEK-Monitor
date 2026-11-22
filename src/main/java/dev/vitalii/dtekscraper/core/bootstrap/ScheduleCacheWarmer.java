package dev.vitalii.dtekscraper.core.bootstrap;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.service.ScheduleSnapshotService;
import dev.vitalii.dtekscraper.core.service.ScheduleSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Log4j2
@Order(1)
@RequiredArgsConstructor
@Component
public class ScheduleCacheWarmer {

    private final ScheduleCache scheduleCache;
    private final ScheduleSnapshotService scheduleSnapshotService;
    private final ScheduleSyncService scheduleSyncService;


    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        // Instant local warmup from database
        warmupCacheFromDatabase();

        // Live check against DTEK to pick up any changes that occurred while offline
        scheduleSyncService.sync();
    }

    private void warmupCacheFromDatabase() {
        scheduleSnapshotService.findLatestSnapshot().ifPresentOrElse(snapshot -> {
                    scheduleCache.updateIfNewer(snapshot);
                    log.info("Warmed cache from database snapshot: published_at={}", snapshot.publishedAt());
                },
                () -> log.info("No schedule snapshots found in database tp warm cache.")
        );
    }
}
