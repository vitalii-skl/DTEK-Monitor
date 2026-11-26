package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekscraper.core.repository.ScheduleSnapshotRepository;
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
