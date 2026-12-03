package dev.vitalii.dtekscraper.core.job;

import dev.vitalii.dtekscraper.core.service.StreetSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "dtek.scheduling.streets.enabled",
        havingValue = "true",
        matchIfMissing = true
)
@Component
public class StreetSynchronizer {

    private final StreetSyncService streetSyncService;


    @Scheduled(cron = "${dtek.scheduling.streets.cron}")
    public void sync() {
        log.info("Running scheduled job to re-synchronize streets...");

        streetSyncService.synchronizeStreets();
    }
}
