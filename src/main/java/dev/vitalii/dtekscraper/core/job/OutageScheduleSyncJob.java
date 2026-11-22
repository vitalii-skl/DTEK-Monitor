package dev.vitalii.dtekscraper.core.job;

import dev.vitalii.dtekscraper.core.service.ScheduleSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component
public class OutageScheduleSyncJob {

    private final ScheduleSyncService scheduleSyncService;


    @Scheduled(cron = "0 */15 * * * *")
    public void runPeriodicSync() {
        scheduleSyncService.sync();
    }
}
