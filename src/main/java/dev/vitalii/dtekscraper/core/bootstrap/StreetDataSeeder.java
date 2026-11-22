package dev.vitalii.dtekscraper.core.bootstrap;

import dev.vitalii.dtekscraper.core.repository.StreetRepository;
import dev.vitalii.dtekscraper.core.service.StreetSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component
public class StreetDataSeeder {

    private final StreetRepository streetRepository;
    private final StreetSyncService streetSyncService;


    @EventListener(ApplicationReadyEvent.class)
    public void populateStreetsOnFirstBoot() {
        if (streetRepository.count() != 0) {
            log.info("Streets already populated. Skipping startup sync.");
            return;
        }

        log.info("Database is empty. Running initial street synchronization...");
        streetSyncService.synchronizeStreets();
    }
}
