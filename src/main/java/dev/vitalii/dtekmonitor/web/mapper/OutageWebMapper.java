package dev.vitalii.dtekmonitor.web.mapper;

import dev.vitalii.dtekmonitor.core.model.BuildingActiveOutage;
import dev.vitalii.dtekmonitor.core.model.StreetActiveOutages;
import dev.vitalii.dtekmonitor.web.dto.response.BuildingActiveOutageResponse;
import dev.vitalii.dtekmonitor.web.dto.response.StreetActiveOutagesResponse;
import org.mapstruct.Mapper;

@Mapper
public interface OutageWebMapper {

    StreetActiveOutagesResponse toResponse(StreetActiveOutages model);

    BuildingActiveOutageResponse toResponse(BuildingActiveOutage model);
}
