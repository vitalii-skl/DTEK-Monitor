package dev.vitalii.dtekscraper.core.job;

import dev.vitalii.dtekscraper.core.service.StreetSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component
public class StreetSyncSchedule {

    private final StreetSyncService streetSyncService;


    @Scheduled(cron = "0 0 3 * * *", zone = "Europe/Kyiv")
    public void synchronizeStreets() {
        log.info("Running scheduled job to re-synchronize streets...");
        streetSyncService.synchronizeStreets();
    }
}
