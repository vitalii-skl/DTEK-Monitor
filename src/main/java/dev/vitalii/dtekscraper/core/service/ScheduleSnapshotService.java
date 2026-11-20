package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekscraper.core.repository.ScheduleSnapshotRepository;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class ScheduleSnapshotService {

    private final ScheduleSnapshotRepository scheduleSnapshotRepository;


    @Transactional
    public void saveSnapshot(OutageScheduleResponse response) {
        scheduleSnapshotRepository.save(new ScheduleSnapshot(response.publishedAt(), response.days()));
    }
}
