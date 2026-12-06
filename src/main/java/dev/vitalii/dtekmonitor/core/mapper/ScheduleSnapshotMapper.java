package dev.vitalii.dtekmonitor.core.mapper;

import dev.vitalii.dtekmonitor.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import org.mapstruct.Mapper;

@Mapper
public interface ScheduleSnapshotMapper {

    Schedule toModel(ScheduleSnapshot snapshot);
}
