package dev.vitalii.dtekscraper.security;

import dev.vitalii.dtekscraper.core.entity.User;
import dev.vitalii.dtekscraper.core.repository.UserRepository;
import dev.vitalii.dtekscraper.web.dto.request.LoginRequest;
import dev.vitalii.dtekscraper.web.dto.request.RegisterRequest;
import dev.vitalii.dtekscraper.web.dto.response.AuthResponse;
import dev.vitalii.dtekscraper.web.exception.DuplicateUserEmailException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@RequiredArgsConstructor
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;


    @Transactional
    public AuthResponse register(RegisterRequest request) {
        final String normalizedEmail = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateUserEmailException(normalizedEmail);
        }

        final String passwordHash = passwordEncoder.encode(request.password());
        final User user = new User(normalizedEmail, passwordHash, Instant.now());

        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name().trim());
        }

        final User saved = userRepository.save(user);

        return issueToken(saved);
    }

    public AuthResponse login(LoginRequest request) {
        final String normalizedEmail = normalizeEmail(request.email());

        final Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        if (!(authentication.getPrincipal() instanceof SecurityUser(User user))) {
            throw new IllegalStateException("Unexpected authentication principal type");
        }

        return issueToken(user);
    }

    private AuthResponse issueToken(User user) {
        final String token = jwtService.generateAccessToken(user);

        return new AuthResponse(token, jwtProperties.accessTokenTtl().toSeconds());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
