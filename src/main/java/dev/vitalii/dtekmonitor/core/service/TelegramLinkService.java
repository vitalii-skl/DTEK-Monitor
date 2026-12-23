package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.cache.TelegramLinkTokenCache;
import dev.vitalii.dtekmonitor.core.config.TelegramNotificationProperties;
import dev.vitalii.dtekmonitor.core.entity.NotificationChannel;
import dev.vitalii.dtekmonitor.core.entity.NotificationChannelConfig;
import dev.vitalii.dtekmonitor.core.entity.User;
import dev.vitalii.dtekmonitor.core.entity.UserNotificationChannel;
import dev.vitalii.dtekmonitor.core.model.NotificationChannelCode;
import dev.vitalii.dtekmonitor.core.repository.NotificationChannelRepository;
import dev.vitalii.dtekmonitor.core.repository.UserNotificationChannelRepository;
import dev.vitalii.dtekmonitor.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class TelegramLinkService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder TOKEN_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final String DEFAULT_LABEL = "Telegram";

    private final TelegramNotificationProperties properties;
    private final TelegramLinkTokenCache tokenCache;
    private final UserRepository userRepository;
    private final NotificationChannelRepository channelRepository;
    private final UserNotificationChannelRepository userChannelRepository;
    private final Clock clock;


    public LinkResult createLink(Long userId) {
        final String botUsername = properties.botUsername();

        if (botUsername == null) {
            throw new IllegalStateException("Telegram bot username is not configured");
        }

        final String token = TOKEN_ENCODER.encodeToString(fillAndGetRandomBytes(32));

        tokenCache.put(token, userId);

        final Instant expiresAt = clock.instant().plus(TelegramLinkTokenCache.TTL);
        final String url = "https://t.me/" + botUsername + "?start=" + token;

        return new LinkResult(url, expiresAt);
    }

    @Transactional
    public boolean completeLink(String token, String chatId) {
        final Optional<Long> userIdOpt = tokenCache.consume(token);

        if (userIdOpt.isEmpty()) {
            return false;
        }

        final Long userId = userIdOpt.get();

        final Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty()) {
            return false;
        }

        final NotificationChannel telegramChannel = channelRepository
                .findByCode(NotificationChannelCode.TELEGRAM)
                .orElseThrow(() -> new IllegalStateException("TELEGRAM channel not in database"));

        final NotificationChannelConfig.Telegram config = new NotificationChannelConfig.Telegram(chatId);
        final Instant now = clock.instant();

        final UserNotificationChannel entity = userChannelRepository
                .findByUserIdAndChannelCodeAndDestinationKey(userId, NotificationChannelCode.TELEGRAM, config.destinationKey())
                .orElseGet(() -> {
                    final UserNotificationChannel created = new UserNotificationChannel();

                    created.setUser(userOpt.get());
                    created.setChannel(telegramChannel);
                    created.setLabel(DEFAULT_LABEL);
                    created.setCreatedAt(now);

                    return created;
                });

        entity.setDestinationKey(config.destinationKey());
        entity.setConfig(config);
        entity.setEnabled(true);
        entity.setUpdatedAt(now);

        userChannelRepository.save(entity);

        return true;
    }

    private byte[] fillAndGetRandomBytes(int size) {
        final byte[] bytes = new byte[size];

        SECURE_RANDOM.nextBytes(bytes);

        return bytes;
    }

    public record LinkResult(
            String url,
            Instant expiresAt
    ) {
    }
}
