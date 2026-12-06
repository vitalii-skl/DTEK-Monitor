package dev.vitalii.dtekscraper.core.model;

import java.util.List;
import java.util.Optional;

public record StreetBuildings(
        String streetName,
        List<Building> buildings
) {
    public record Building(
            String number,
            List<String> groups
    ) {
    }

    public Optional<Building> findBuilding(String number) {
        if (buildings == null || number == null) {
            return Optional.empty();
        }
        return buildings.stream()
                .filter(building -> number.equals(building.number()))
                .findFirst();
    }
}
