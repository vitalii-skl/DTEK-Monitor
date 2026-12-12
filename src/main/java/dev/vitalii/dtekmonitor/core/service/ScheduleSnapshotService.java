package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import dev.vitalii.dtekmonitor.core.repository.ScheduleSnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class ScheduleSnapshotService {

    private final ScheduleSnapshotRepository scheduleSnapshotRepository;
    private final ScheduleNotificationService scheduleNotificationService;


    @Transactional
    public void saveSnapshot(
            ScheduleSnapshot scheduleSnapshot,
            @Nullable Schedule previous,
            Schedule incoming) {
        scheduleSnapshotRepository.saveAndFlush(scheduleSnapshot);

        if (previous != null) {
            scheduleNotificationService.enqueueScheduleChanged(previous, incoming);
        }
    }

    @Transactional(readOnly = true)
    public Optional<ScheduleSnapshot> findLatest() {
        return scheduleSnapshotRepository.findFirstByOrderByPublishedAtDesc();
    }
}
