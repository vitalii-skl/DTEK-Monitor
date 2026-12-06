package dev.vitalii.dtekmonitor.security;

import dev.vitalii.dtekmonitor.core.entity.User;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record SecurityUser(
        User user
) implements UserDetails {

    @NonNull
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPasswordHash();
    }

    @NonNull
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isEnabled() {
        return user.getDeactivatedAt() == null;
    }

    @NonNull
    @Override
    public String toString() {
        return "SecurityUser{userId=%s, email=%s, passwordHash=[PROTECTED], role=%s, active=%s}"
                .formatted(user.getId(), user.getEmail(), user.getRole().name(), isEnabled());
    }
}
