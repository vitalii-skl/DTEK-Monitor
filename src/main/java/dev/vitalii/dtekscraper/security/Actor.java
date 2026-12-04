package dev.vitalii.dtekscraper.security;

import org.jspecify.annotations.NonNull;
import org.springframework.security.core.AuthenticatedPrincipal;

public record Actor(
        Long id,
        String email
) implements AuthenticatedPrincipal {

    @NonNull
    @Override
    public String getName() {
        return this.email;
    }
}
