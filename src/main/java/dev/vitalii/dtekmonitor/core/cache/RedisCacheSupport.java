package dev.vitalii.dtekmonitor.core.cache;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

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
}
