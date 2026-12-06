package dev.vitalii.dtekmonitor.integration.dto;

import jakarta.annotation.Nullable;

public record CheckDisconUpdateRequest(
        @Nullable String update
) {
}
