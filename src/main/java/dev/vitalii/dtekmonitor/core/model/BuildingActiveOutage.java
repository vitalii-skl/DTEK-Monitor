package dev.vitalii.dtekmonitor.core.model;

import java.time.Instant;

public record BuildingActiveOutage(
        String streetName,
        OutageBuilding building,
        Instant reportedAt
) {
}
