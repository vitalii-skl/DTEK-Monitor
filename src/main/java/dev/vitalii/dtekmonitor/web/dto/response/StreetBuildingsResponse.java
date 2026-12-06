package dev.vitalii.dtekmonitor.web.dto.response;

import java.util.List;

public record StreetBuildingsResponse(
        String streetName,
        List<Building> buildings
) {
    public record Building(
            String number,
            List<String> groups
    ) {
    }
}
