package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.StreetsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Service
public class StreetSyncService {

    private final DtekScraperService dtekScraperService;
    private final StreetReconciliationService streetReconciliationService;


    public void synchronizeStreets() {
        final StreetsResponse response = dtekScraperService.getStreets();

        if (isStreetsEmpty(response)) {
            log.warn("Failed to fetch streets from DTEK: Response was empty or returned result=false.");
            return;
        }

        final Set<String> names = normalize(response);

        if (names.isEmpty()) {
            log.warn("Failed to fetch streets from DTEK: no valid street names received.");
            return;
        }

        streetReconciliationService.reconcile(names);
    }

    private boolean isStreetsEmpty(StreetsResponse response) {
        return response == null
                || !Boolean.TRUE.equals(response.result())
                || response.streets() == null
                || response.streets().isEmpty();
    }

    private Set<String> normalize(StreetsResponse response) {
        return response.streets()
                .stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toSet());
    }
}
