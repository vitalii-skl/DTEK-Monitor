package dev.vitalii.dtekscraper.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@RequiredArgsConstructor
@Component
public class RefreshTokenCookieFactory {

    private final RefreshTokenProperties refreshTokenProperties;


    public ResponseCookie create(String rawToken) {
        final RefreshTokenProperties.CookieProperties cookie = refreshTokenProperties.cookie();

        return ResponseCookie.from(cookie.name(), rawToken)
                .httpOnly(true)
                .secure(cookie.secure())
                .sameSite(cookie.sameSite())
                .path(cookie.path())
                .maxAge(refreshTokenProperties.ttl())
                .build();
    }

    public ResponseCookie clear() {
        final RefreshTokenProperties.CookieProperties cookie = refreshTokenProperties.cookie();

        return ResponseCookie.from(cookie.name(), "")
                .httpOnly(true)
                .secure(cookie.secure())
                .sameSite(cookie.sameSite())
                .path(cookie.path())
                .maxAge(Duration.ZERO)
                .build();
    }

    public String cookieName() {
        return refreshTokenProperties.cookie().name();
    }
}
