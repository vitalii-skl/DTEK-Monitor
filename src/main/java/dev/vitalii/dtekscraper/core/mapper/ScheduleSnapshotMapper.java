package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.model.Day;
import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface ScheduleSnapshotMapper {

    List<Day> toModels(List<ScheduleResponse.Day> days);

    List<ScheduleResponse.Day> toResponse(List<Day> days);
}
