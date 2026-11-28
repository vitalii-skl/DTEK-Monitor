package dev.vitalii.dtekscraper.web.mapper;

import dev.vitalii.dtekscraper.core.model.StreetBuildings;
import dev.vitalii.dtekscraper.web.dto.response.StreetBuildingsResponse;
import org.mapstruct.Mapper;

@Mapper
public interface StreetBuildingsWebMapper {

    StreetBuildingsResponse toResponse(StreetBuildings streetBuildings);
}
