package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.model.DailySchedule;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface ScheduleSnapshotMapper {

    List<DailySchedule> toDailySchedules(List<OutageScheduleResponse.DailyScheduleDto> dailySchedules);

    DailySchedule toDailySchedule(OutageScheduleResponse.DailyScheduleDto dailySchedule);

    DailySchedule.GroupSchedule toGroupSchedule(OutageScheduleResponse.GroupScheduleDto groupSchedule);

    List<OutageScheduleResponse.DailyScheduleDto> toDailyScheduleDtos(List<DailySchedule> days);
}
