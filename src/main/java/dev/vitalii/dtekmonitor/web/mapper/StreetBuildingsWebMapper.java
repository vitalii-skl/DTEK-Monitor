package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import dev.vitalii.dtekmonitor.web.dto.response.StreetBuildingsResponse;
import org.mapstruct.Mapper;

@Mapper
public interface StreetBuildingsWebMapper {

    StreetBuildingsResponse toResponse(StreetBuildings streetBuildings);
}
