package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.security.AuthService;
import dev.vitalii.dtekmonitor.security.AuthTokens;
import dev.vitalii.dtekmonitor.security.RefreshTokenCookieFactory;
import dev.vitalii.dtekmonitor.web.dto.request.LoginRequest;
import dev.vitalii.dtekmonitor.web.dto.request.RegisterRequest;
import dev.vitalii.dtekmonitor.web.dto.response.AuthResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = "${security.refresh-token.cookie.name:refresh_token}", required = false) final String refreshToken
    ) {
        final AuthTokens tokens = authService.refresh(refreshToken);

        return withRefreshCookie(HttpStatus.OK, tokens);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "${security.refresh-token.cookie.name:refresh_token}", required = false) final String refreshToken
    ) {
        authService.logout(refreshToken);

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
}
