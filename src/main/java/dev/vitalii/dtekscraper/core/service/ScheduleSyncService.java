package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.ScheduleCache;
import dev.vitalii.dtekscraper.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekscraper.core.model.Schedule;
import dev.vitalii.dtekscraper.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateRequest;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateResponse;
import dev.vitalii.dtekscraper.integration.exception.DtekException;
import dev.vitalii.dtekscraper.integration.mapper.DtekScheduleMapper;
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
    private final DtekScheduleMapper dtekScheduleMapper;


    public void sync() {
        try {
            final CheckDisconUpdateResponse rawResponse = dtekScraperService.checkDisconUpdate(
                    new CheckDisconUpdateRequest(
                            DtekDateTimeConverter.toDtekString(scheduleCache.getLastPublishedAt()))
            );

            final Schedule schedule = dtekScheduleMapper.toModel(rawResponse);

            if (isEmptySchedule(schedule)) {
                log.info("Received empty schedule payload from DTEK; keeping existing cache.");
                return;
            }

            if (scheduleCache.isNewer(schedule)) {
                scheduleSnapshotService.saveSnapshot(new ScheduleSnapshot(schedule.publishedAt(), schedule.days()));
                scheduleCache.updateIfNewer(schedule);
                log.info("Persisted and cached new DTEK schedule: publishedAt={}", schedule.publishedAt());
            } else {
                log.info("DTEK schedule unchanged: publishedAt={}", schedule.publishedAt());
            }
        } catch (DtekException e) {
            log.warn("Skipping DTEK schedule sync - upstream unavailable: {}", e.getMessage());
            log.debug("DTEK sync failure details", e);
        } catch (Exception e) {
            log.error("Failed to sync DTEK schedule: Unexpected error", e);
        }
    }

    private boolean isEmptySchedule(Schedule schedule) {
        return schedule == null
                || schedule.publishedAt() == null
                || schedule.days() == null
                || schedule.days().isEmpty();
    }
}
