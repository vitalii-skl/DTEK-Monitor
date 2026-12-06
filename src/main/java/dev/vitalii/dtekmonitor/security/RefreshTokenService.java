package dev.vitalii.dtekmonitor.security;

import dev.vitalii.dtekmonitor.core.entity.RefreshToken;
import dev.vitalii.dtekmonitor.core.entity.User;
import dev.vitalii.dtekmonitor.core.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Log4j2
@RequiredArgsConstructor
@Service
public class RefreshTokenService {

    public record RotatedRefreshToken(
            User user,
            String rawToken) {
    }

    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final HexFormat HEX_FORMAT = HexFormat.of();

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenProperties refreshTokenProperties;
    private final Clock clock;


    @Transactional
    public String issue(User user) {
        return createAndSave(user, clock.instant());
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public RotatedRefreshToken rotate(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidRefreshTokenException("Refresh token is missing");
        }

        final RefreshToken existing = refreshTokenRepository.findWithUserByTokenHash(hash(rawToken))
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        final Instant now = clock.instant();
        final User user = existing.getUser();

        if (existing.isRevoked()) {
            log.warn("Refresh token reuse detected for userId={}; revoking all active tokens", user.getId());

            refreshTokenRepository.revokeAllActiveByUserId(user.getId(), now);

            throw new InvalidRefreshTokenException("Refresh token has already been used");
        }

        if (existing.isExpired(now)) {
            throw new InvalidRefreshTokenException("Refresh token has expired");
        }

        if (user.getDeactivatedAt() != null) {
            refreshTokenRepository.revokeAllActiveByUserId(user.getId(), now);

            throw new InvalidRefreshTokenException("User account is deactivated");
        }

        existing.revoke(now);

        final String nextRawToken = createAndSave(user, now);

        return new RotatedRefreshToken(user, nextRawToken);
    }

    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        refreshTokenRepository.findByTokenHash(hash(rawToken))
                .filter(token -> !token.isRevoked())
                .ifPresent(token -> token.revoke(clock.instant()));
    }

    private String createAndSave(User user, Instant now) {
        final String rawToken = generateRawToken();

        final RefreshToken token = new RefreshToken(
                user,
                hash(rawToken),
                now.plus(refreshTokenProperties.ttl()),
                now
        );

        refreshTokenRepository.save(token);

        return rawToken;
    }

    private String generateRawToken() {
        final byte[] bytes = new byte[TOKEN_BYTE_LENGTH];

        SECURE_RANDOM.nextBytes(bytes);

        return BASE64_URL_ENCODER.encodeToString(bytes);
    }

    private String hash(String rawToken) {
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");

            final byte[] hashBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));

            return HEX_FORMAT.formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
