package dev.vitalii.dtekmonitor.integration.dtek.dto;

import jakarta.annotation.Nullable;

public record CheckDisconUpdateRequest(
        @Nullable String update
) {
}
