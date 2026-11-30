package dev.vitalii.dtekscraper.web.dto.request;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(max = 100) String name
) {
}
