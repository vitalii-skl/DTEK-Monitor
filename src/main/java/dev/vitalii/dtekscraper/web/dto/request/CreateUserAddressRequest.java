package dev.vitalii.dtekscraper.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserAddressRequest(
        @NotNull Long streetId,
        @NotBlank @Size(max = 32) String building
) {
}
