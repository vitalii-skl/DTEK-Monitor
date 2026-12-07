package dev.vitalii.dtekmonitor.core.model;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public record StreetActiveOutages(
        String streetName,
        List<Building> buildings,
        Instant reportedAt
) {
    public Optional<OutageDetail> findByBuildingNumber(String buildingNumber) {
        if (buildingNumber == null || buildings == null) {
            return Optional.empty();
        }
        return buildings.stream()
                .filter(building -> buildingNumber.equals(building.number()))
                .findFirst()
                .map(Building::detail);
    }

    public record Building(
            String number,
            OutageDetail detail
    ) {
    }
}
