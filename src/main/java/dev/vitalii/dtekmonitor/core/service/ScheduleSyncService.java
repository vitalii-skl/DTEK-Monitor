package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.cache.ScheduleCache;
import dev.vitalii.dtekmonitor.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import dev.vitalii.dtekmonitor.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekmonitor.integration.dtek.DtekMonitorService;
import dev.vitalii.dtekmonitor.integration.dtek.dto.CheckDisconUpdateRequest;
import dev.vitalii.dtekmonitor.integration.dtek.dto.CheckDisconUpdateResponse;
import dev.vitalii.dtekmonitor.integration.dtek.exception.DtekException;
import dev.vitalii.dtekmonitor.integration.dtek.mapper.DtekScheduleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Log4j2
@RequiredArgsConstructor
@Service
public class ScheduleSyncService {

    private final ScheduleCache scheduleCache;
    private final ScheduleSnapshotService scheduleSnapshotService;
    private final DtekMonitorService dtekMonitorService;
    private final DtekScheduleMapper dtekScheduleMapper;


    public void sync() {
        try {
            final CheckDisconUpdateResponse rawResponse = dtekMonitorService.checkDisconUpdate(
                    new CheckDisconUpdateRequest(
                            DtekDateTimeConverter.toDateTime(scheduleCache.getLastPublishedAt()))
            );

            final Schedule schedule = dtekScheduleMapper.toModel(rawResponse);

            if (isEmptySchedule(schedule)) {
                log.info("Received empty schedule payload from DTEK; keeping existing cache.");
                return;
            }

            if (scheduleCache.isNewer(schedule)) {
                final Optional<Schedule> previous = scheduleCache.getActiveSchedule();

                scheduleSnapshotService.saveSnapshot(
                        new ScheduleSnapshot(schedule.publishedAt(), schedule.days()),
                        previous.orElse(null),
                        schedule
                );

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
