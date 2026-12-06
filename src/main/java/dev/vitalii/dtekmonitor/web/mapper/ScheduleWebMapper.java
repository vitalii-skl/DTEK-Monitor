package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.model.Schedule;
import dev.vitalii.dtekmonitor.web.dto.response.ScheduleResponse;
import org.mapstruct.Mapper;

@Mapper
public interface ScheduleWebMapper {

    ScheduleResponse toResponse(Schedule schedule);
}
