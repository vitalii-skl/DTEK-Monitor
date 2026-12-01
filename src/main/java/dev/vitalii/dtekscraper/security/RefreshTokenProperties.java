package dev.vitalii.dtekscraper.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "security.refresh-token")
public record RefreshTokenProperties(
        Duration ttl,
        CookieProperties cookie
) {
    public record CookieProperties(
            String name,
            String path,
            boolean secure,
            String sameSite
    ) {
    }
}
