package dev.vitalii.dtekmonitor.integration.dtek.dto;

import java.util.List;

public record StreetsResponse(
        Boolean result,
        List<String> streets
) {
}
