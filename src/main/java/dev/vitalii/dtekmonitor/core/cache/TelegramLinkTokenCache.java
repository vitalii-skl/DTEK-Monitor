package dev.vitalii.dtekmonitor.core.cache;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class TelegramLinkTokenCache {

    public static final Duration TTL = Duration.ofMinutes(15);

    private static final String KEY_PREFIX = RedisCacheSupport.KEY_PREFIX + "tg:link-token:";

    private final RedisCacheSupport cache;


    public void put(String token, Long userId) {
        cache.set(KEY_PREFIX + token, userId, TTL);
    }

    public Optional<Long> consume(@Nullable String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return cache.getAndDelete(KEY_PREFIX + token, Long.class);
    }
}
