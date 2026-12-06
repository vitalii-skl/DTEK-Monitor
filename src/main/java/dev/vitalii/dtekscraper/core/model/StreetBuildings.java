package dev.vitalii.dtekscraper.core.model;

import java.util.List;

public record StreetBuildings(
        String streetName,
        List<Building> buildings
) {
    public record Building(
            String number,
            List<String> groups
    ) {
    }
}
