package dev.vitalii.dtekmonitor.core.cache;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Component
class RedisCacheSupport {

    static final String KEY_PREFIX = "dtek:cache:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;


    <T> Optional<T> get(String key, Class<T> type) {
        final String raw = redisTemplate.opsForValue().get(key);

        return raw != null
                ? Optional.of(objectMapper.readValue(raw, type))
                : Optional.empty();
    }

    void set(String key, Object value, @Nullable Duration ttl) {
        final String json = objectMapper.writeValueAsString(value);

        if (ttl != null) {
            redisTemplate.opsForValue().set(key, json, ttl);
        } else {
            redisTemplate.opsForValue().set(key, json);
        }
    }

    Set<String> scanKeys(String pattern) {
        final Set<String> keys = new HashSet<>();

        final ScanOptions options = ScanOptions.scanOptions()
                .match(pattern)
                .count(100)
                .build();

        try (Cursor<String> cursor = redisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                keys.add(cursor.next());
            }
        }

        return keys;
    }

    void delete(Collection<String> keys) {
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    <T> Optional<T> getAndDelete(@Nullable String key, Class<T> keyClass) {
        if (key == null || keyClass == null) {
            return Optional.empty();
        }

        final String value = redisTemplate.opsForValue().getAndDelete(key);

        if (value == null) {
            return Optional.empty();
        }

        return Optional.of(
                objectMapper.readValue(value, keyClass)
        );
    }
}
