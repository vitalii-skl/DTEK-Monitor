package dev.vitalii.dtekmonitor.core.job;

import dev.vitalii.dtekmonitor.core.entity.Street;
import dev.vitalii.dtekmonitor.core.service.BuildingService;
import dev.vitalii.dtekmonitor.core.service.StreetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "dtek.sync.outages.enabled",
        havingValue = "true",
        matchIfMissing = true
)
@Component
public class StreetOutageSynchronizer {

    private final StreetService streetService;
    private final BuildingService buildingService;

    @Value("${dtek.sync.outages.delay-between-requests-min:30s}")
    private Duration minDelayBetweenRequests;

    @Value("${dtek.sync.outages.delay-between-requests-max:60s}")
    private Duration maxDelayBetweenRequests;


    @Scheduled(
            initialDelayString = "${dtek.sync.outages.initial-delay:1m}",
            fixedDelayString = "${dtek.sync.outages.fixed-delay:5m}"
    )
    public void syncMonitoredStreets() {
        final List<Street> monitoredStreets = streetService.findMonitoredStreets();

        if (monitoredStreets.isEmpty()) {
            buildingService.evictUnmonitoredOutages(Set.of());

            log.debug("No monitored streets found; cleared active outages cache");

            return;
        }

        int refreshed = 0;
        int failed = 0;
        boolean cycleAborted = false;

        for (int i = 0; i < monitoredStreets.size(); i++) {
            final Street street = monitoredStreets.get(i);

            try {
                buildingService.refreshStreet(street);
                refreshed++;
            } catch (Exception e) {
                failed++;

                if (isRateLimitedOrBlocked(e)) {
                    log.error(
                            "Sync aborted: Imperva/Rate-limit detected on street '{}' (id={}). Error: {}",
                            street.getName(), street.getId(), e.getMessage()
                    );
                    cycleAborted = true;
                    break;
                }

                log.warn(
                        "Failed to refresh active outages for street '{}' (id={}): {}",
                        street.getName(), street.getId(), e.getMessage()
                );
            }

            if ((i < monitoredStreets.size() - 1)
                    && !applyRandomDelay()) {
                log.info("Street outage sync stopped due to thread interruption");
                cycleAborted = true;
                break;
            }
        }

        if (!cycleAborted) {
            final Set<Long> monitoredIds = monitoredStreets.stream()
                    .map(Street::getId)
                    .collect(Collectors.toSet());

            buildingService.evictUnmonitoredOutages(monitoredIds);

            log.info(
                    "Street outage synchronization completed: total={}, refreshed={}, failed={}",
                    monitoredStreets.size(), refreshed, failed
            );
        } else {
            log.warn(
                    "Street outage sync aborted early: {}/{} processed before blocking. Cache eviction skipped.",
                    refreshed + failed, monitoredStreets.size()
            );
        }
    }

    private boolean isRateLimitedOrBlocked(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof HttpStatusCodeException httpException
                    && isForbiddenOrTooManyRequests(httpException.getStatusCode())) {
                return true;
            }

            if (hasForbiddenOrTooManyRequestsOrIncapsula(current.getMessage())) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }

    private static boolean isForbiddenOrTooManyRequests(HttpStatusCode statusCode) {
        return HttpStatus.FORBIDDEN.equals(statusCode)
                || HttpStatus.TOO_MANY_REQUESTS.equals(statusCode);
    }

    private static boolean hasForbiddenOrTooManyRequestsOrIncapsula(String message) {
        if (message == null || message.isBlank()) {
            return false;
        }
        final String lower = message.toLowerCase(Locale.ROOT);
        return lower.contains("403")
                || lower.contains("429")
                || lower.contains("incapsula")
                || lower.contains("too many requests")
                || lower.contains("forbidden");
    }

    private boolean applyRandomDelay() {
        final long minMs = minDelayBetweenRequests.toMillis();
        final long maxMs = maxDelayBetweenRequests.toMillis();
        final long sleepTime = ThreadLocalRandom.current().nextLong(minMs, maxMs + 1);

        try {
            Thread.sleep(sleepTime);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Sync interrupted during throttle delay: {}", e.getMessage());
            return false;
        }
    }
}
