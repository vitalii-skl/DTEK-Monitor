package dev.vitalii.dtekmonitor.web.dto.response;

import java.time.Instant;
import java.util.List;

public record UserAddressResponse(
        Long id,
        Long streetId,
        String streetName,
        String building,
        List<String> groups,
        String label,
        boolean enabled,
        boolean main,
        Instant groupsSyncedAt,
        Instant createdAt
) {
}
