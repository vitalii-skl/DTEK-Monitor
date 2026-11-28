package dev.vitalii.dtekscraper.web.dto.response;

import java.util.List;

public record StreetBuildingsResponse(
        String streetName,
        List<String> buildingNumbers
) {
}
