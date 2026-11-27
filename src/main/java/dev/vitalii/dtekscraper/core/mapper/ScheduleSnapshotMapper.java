package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekscraper.core.model.Schedule;
import org.mapstruct.Mapper;

@Mapper
public interface ScheduleSnapshotMapper {

    Schedule toModel(ScheduleSnapshot snapshot);
}
