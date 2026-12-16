package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.model.Schedule;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class ScheduleCache {

    private static final String KEY = RedisCacheSupport.KEY_PREFIX + "schedule:latest";
    private static final String FIELD_PUBLISHED_AT = "publishedAtMs";
    private static final String FIELD_PAYLOAD = "payload";


    private static final RedisScript<Long> UPDATE_IF_NEWER_SCRIPT = new DefaultRedisScript<>(
            """
                    local current = redis.call('HGET', KEYS[1], 'publishedAtMs')
                    if (not current) or (tonumber(ARGV[1]) > tonumber(current)) then
                        redis.call('HSET', KEYS[1], 'publishedAtMs', ARGV[1], 'payload', ARGV[2])
                        return 1
                    end
                    return 0
                    """,
            Long.class
    );

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;


    @Nullable
    public Instant getLastPublishedAt() {
        final Object raw = redisTemplate.opsForHash().get(KEY, FIELD_PUBLISHED_AT);

        if (raw == null) {
            return null;
        }

        return Instant.ofEpochMilli(Long.parseLong(raw.toString()));
    }

    public Optional<Schedule> getActiveSchedule() {
        final Object raw = redisTemplate.opsForHash().get(KEY, FIELD_PAYLOAD);

        if (raw == null) {
            return Optional.empty();
        }

        return Optional.of(objectMapper.readValue(raw.toString(), Schedule.class));
    }

    public boolean isNewer(@Nullable Schedule incoming) {
        if (incoming == null || incoming.publishedAt() == null) {
            return false;
        }

        final Instant currentPublishedAt = getLastPublishedAt();

        return currentPublishedAt == null || incoming.publishedAt().isAfter(currentPublishedAt);
    }

    public void updateIfNewer(@Nullable Schedule incoming) {
        if (incoming == null || incoming.publishedAt() == null) {
            return;
        }

        final String publishedAtMs = String.valueOf(incoming.publishedAt().toEpochMilli());
        final String payload = objectMapper.writeValueAsString(incoming);

        redisTemplate.execute(UPDATE_IF_NEWER_SCRIPT, List.of(KEY), publishedAtMs, payload);
    }
}
