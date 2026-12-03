package dev.vitalii.dtekscraper.core.job;

import dev.vitalii.dtekscraper.core.service.ScheduleSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "dtek.scheduling.schedule.enabled",
        havingValue = "true",
        matchIfMissing = true
)
@Component
public class SchedulePoller {

    private final ScheduleSyncService scheduleSyncService;


    @Scheduled(cron = "${dtek.scheduling.schedule.cron}")
    public void poll() {
        scheduleSyncService.sync();
    }
}
