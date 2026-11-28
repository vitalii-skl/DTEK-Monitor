package dev.vitalii.dtekscraper.core.model;

import java.util.List;

public record StreetBuildings(
        String streetName,
        List<String> buildingNumbers
) {
}
