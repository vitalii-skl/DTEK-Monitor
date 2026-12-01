package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.security.AuthService;
import dev.vitalii.dtekscraper.web.dto.request.LoginRequest;
import dev.vitalii.dtekscraper.web.dto.request.RegisterRequest;
import dev.vitalii.dtekscraper.web.dto.response.AuthResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;


    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
