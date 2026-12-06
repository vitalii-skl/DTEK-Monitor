package dev.vitalii.dtekmonitor.core.repository;

import dev.vitalii.dtekmonitor.core.entity.ScheduleSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScheduleSnapshotRepository extends JpaRepository<ScheduleSnapshot, Long> {

    Optional<ScheduleSnapshot> findFirstByOrderByPublishedAtDesc();
}
