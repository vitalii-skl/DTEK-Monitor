package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.model.Schedule;
import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;
import org.mapstruct.Mapper;

@Mapper
public interface ScheduleResponseMapper {

    ScheduleResponse toResponse(Schedule schedule);
}
