package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekmonitor.core.repository.ScheduleSnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class ScheduleSnapshotService {

    private final ScheduleSnapshotRepository scheduleSnapshotRepository;


    @Transactional
    public void saveSnapshot(ScheduleSnapshot scheduleSnapshot) {
        scheduleSnapshotRepository.save(scheduleSnapshot);
    }

    @Transactional(readOnly = true)
    public Optional<ScheduleSnapshot> findLatest() {
        return scheduleSnapshotRepository.findFirstByOrderByPublishedAtDesc();
    }
}
