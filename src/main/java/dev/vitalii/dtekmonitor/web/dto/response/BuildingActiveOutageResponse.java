package dev.vitalii.dtekmonitor.web.dto.response;

import java.time.Instant;

public record BuildingActiveOutageResponse(
        String streetName,
        BuildingOutageDto building,
        Instant reportedAt
) {
}
