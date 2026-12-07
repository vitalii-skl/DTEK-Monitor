package dev.vitalii.dtekmonitor.web.dto.response;

import java.time.Instant;
import java.util.List;

public record StreetActiveOutagesResponse(
        String streetName,
        List<BuildingOutageDto> buildings,
        Instant reportedAt
) {
}
