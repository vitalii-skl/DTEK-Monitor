package dev.vitalii.dtekmonitor.core.bootstrap;

import dev.vitalii.dtekmonitor.core.service.StreetSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "dtek.sync.streets.enabled",
        havingValue = "true",
        matchIfMissing = true
)
@Component
public class StreetStartupSyncRunner {

    private final StreetSyncService streetSyncService;


    @EventListener(ApplicationReadyEvent.class)
    public void run() {
        log.info("Running street synchronization on application startup...");

        try {
            streetSyncService.synchronizeStreets();
        } catch (Exception e) {
            log.error("Startup street synchronization failed; will retry on next scheduled run", e);
        }
    }
}
