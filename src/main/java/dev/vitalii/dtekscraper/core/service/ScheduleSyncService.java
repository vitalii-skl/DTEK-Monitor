package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.mapper.ScheduleMapper;
import dev.vitalii.dtekscraper.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateRequest;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateResponse;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Log4j2
@RequiredArgsConstructor
@Service
public class ScheduleSyncService {

    private final ScheduleCache scheduleCache;
    private final ScheduleSnapshotService scheduleSnapshotService;
    private final DtekScraperService dtekScraperService;
    private final ScheduleMapper scheduleMapper;


    public void sync() {
        try {
            final CheckDisconUpdateResponse rawResponse = dtekScraperService.checkDisconUpdate(
                    new CheckDisconUpdateRequest(
                            DtekDateTimeConverter.toDtekString(scheduleCache.getLastPublishedAt()))
            );

            final OutageScheduleResponse response = scheduleMapper.toWebDto(rawResponse);

            if (isEmptySchedule(response)) {
                log.info("Received empty schedule payload from DTEK; keeping existing cache.");
                return;
            }

            if (scheduleCache.isNewer(response)) {
                scheduleSnapshotService.saveSnapshot(response);
                scheduleCache.updateIfNewer(response);
                log.info("Persisted and cached new DTEK schedule: publishedAt={}", response.publishedAt());
            } else {
                log.info("DTEK schedule unchanged: publishedAt={}", response.publishedAt());
            }
        } catch (Exception e) {
            log.error("Failed to sync DTEK schedule", e);
        }
    }

    private boolean isEmptySchedule(OutageScheduleResponse response) {
        return response == null
                || response.publishedAt() == null
                || response.days() == null
                || response.days().isEmpty();
    }
}
