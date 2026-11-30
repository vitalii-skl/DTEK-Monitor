package dev.vitalii.dtekscraper.web.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank @Email @Size(max = 100) String email,
        @Size(max = 100) String name
) {
}
