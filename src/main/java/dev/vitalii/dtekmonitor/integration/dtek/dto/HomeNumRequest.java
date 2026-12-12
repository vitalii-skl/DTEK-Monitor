package dev.vitalii.dtekmonitor.integration.dtek.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotEmpty;

public record HomeNumRequest(
        @NotEmpty String street,
        @Nullable String houseNum,
        @Nullable String updateFact
) {
    public static HomeNumRequest forStreet(String street) {
        return new HomeNumRequest(street, null, null);
    }
}
