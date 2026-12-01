package dev.vitalii.dtekscraper.security;

import dev.vitalii.dtekscraper.core.entity.User;
import dev.vitalii.dtekscraper.core.repository.UserRepository;
import dev.vitalii.dtekscraper.web.dto.request.LoginRequest;
import dev.vitalii.dtekscraper.web.dto.request.RegisterRequest;
import dev.vitalii.dtekscraper.web.exception.DuplicateUserEmailException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Locale;

@RequiredArgsConstructor
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final RefreshTokenService refreshTokenService;
    private final Clock clock;


    @Transactional
    public AuthTokens register(RegisterRequest request) {
        final String normalizedEmail = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateUserEmailException(normalizedEmail);
        }

        final String passwordHash = passwordEncoder.encode(request.password());
        final User user = new User(normalizedEmail, passwordHash, clock.instant());

        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name().trim());
        }

        final User saved = userRepository.save(user);

        return issueTokens(saved);
    }

    public AuthTokens login(LoginRequest request) {
        final String normalizedEmail = normalizeEmail(request.email());

        final Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        if (!(authentication.getPrincipal() instanceof SecurityUser(User user))) {
            throw new IllegalStateException("Unexpected authentication principal type");
        }

        return issueTokens(user);
    }

    public AuthTokens refresh(String rawRefreshToken) {
        final RefreshTokenService.RotatedRefreshToken rotated = refreshTokenService.rotate(rawRefreshToken);

        return buildAuthTokens(rotated.user(), rotated.rawToken());
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private AuthTokens issueTokens(User user) {
        final String refreshToken = refreshTokenService.issue(user);

        return buildAuthTokens(user, refreshToken);
    }

    private AuthTokens buildAuthTokens(User user, String refreshToken) {
        final String accessToken = jwtService.generateAccessToken(user);

        return new AuthTokens(accessToken, jwtProperties.ttl().toSeconds(), refreshToken);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
