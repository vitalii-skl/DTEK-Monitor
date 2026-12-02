package dev.vitalii.dtekscraper.core.job;

import dev.vitalii.dtekscraper.core.service.ScheduleSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SchedulePoller {

    private final ScheduleSyncService scheduleSyncService;


    @Scheduled(cron = "0 */5 * * * *")
    public void poll() {
        scheduleSyncService.sync();
    }
}
