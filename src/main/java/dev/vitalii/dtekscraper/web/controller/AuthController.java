package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.security.AuthService;
import dev.vitalii.dtekscraper.security.AuthTokens;
import dev.vitalii.dtekscraper.security.RefreshTokenCookieFactory;
import dev.vitalii.dtekscraper.web.dto.request.LoginRequest;
import dev.vitalii.dtekscraper.web.dto.request.RegisterRequest;
import dev.vitalii.dtekscraper.web.dto.response.AuthResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.WebUtils;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenCookieFactory refreshTokenCookieFactory;


    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        final AuthTokens tokens = authService.register(request);

        return withRefreshCookie(HttpStatus.CREATED, tokens);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        final AuthTokens tokens = authService.login(request);

        return withRefreshCookie(HttpStatus.OK, tokens);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(HttpServletRequest request) {
        final String rawRefreshToken = extractRefreshToken(request);
        final AuthTokens tokens = authService.refresh(rawRefreshToken);

        return withRefreshCookie(HttpStatus.OK, tokens);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        final String rawRefreshToken = extractRefreshToken(request);

        authService.logout(rawRefreshToken);

        final ResponseCookie clearedCookie = refreshTokenCookieFactory.clear();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clearedCookie.toString())
                .build();
    }

    private ResponseEntity<AuthResponse> withRefreshCookie(HttpStatus status, AuthTokens tokens) {
        final ResponseCookie cookie = refreshTokenCookieFactory.create(tokens.refreshToken());

        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(tokens.toResponse());
    }

    private String extractRefreshToken(HttpServletRequest request) {
        final Cookie cookie = WebUtils.getCookie(request, refreshTokenCookieFactory.cookieName());

        return cookie != null
                ? cookie.getValue()
                : null;
    }
}
