package dev.vitalii.dtekscraper.core.repository;

import dev.vitalii.dtekscraper.core.entity.ScheduleSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScheduleSnapshotRepository extends JpaRepository<ScheduleSnapshot, Long> {

    Optional<ScheduleSnapshot> findFirstByOrderByPublishedAtDesc();
}
