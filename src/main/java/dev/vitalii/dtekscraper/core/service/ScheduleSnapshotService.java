package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekscraper.core.mapper.ScheduleSnapshotMapper;
import dev.vitalii.dtekscraper.core.repository.ScheduleSnapshotRepository;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class ScheduleSnapshotService {

    private final ScheduleSnapshotRepository scheduleSnapshotRepository;
    private final ScheduleSnapshotMapper scheduleSnapshotMapper;


    @Transactional
    public void saveSnapshot(OutageScheduleResponse response) {
        scheduleSnapshotRepository.save(
                new ScheduleSnapshot(
                        response.publishedAt(),
                        scheduleSnapshotMapper.toDailySchedules(response.days())
                )
        );
    }

    @Transactional(readOnly = true)
    public Optional<OutageScheduleResponse> findLatestSnapshot() {
        return scheduleSnapshotRepository.findFirstByOrderByPublishedAtDesc()
                .map(snapshot ->
                        new OutageScheduleResponse(
                                snapshot.getPublishedAt(),
                                scheduleSnapshotMapper.toDailyScheduleDtos(snapshot.getDays())
                        )
                );
    }
}
