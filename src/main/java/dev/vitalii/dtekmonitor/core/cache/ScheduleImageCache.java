package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.entity.NotificationPayload.ScheduleData;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class ScheduleImageCache {

    private static final String KEY_PREFIX = RedisCacheSupport.KEY_PREFIX + "schedule-img:";
    private static final Duration TTL = Duration.ofHours(6);

    private final RedisCacheSupport cache;


    public Optional<byte[]> get(@Nullable ScheduleData data) {
        if (isInvalid(data)) {
            return Optional.empty();
        }

        return cache.get(key(data), byte[].class);
    }

    public void put(@Nullable ScheduleData data, byte @Nullable [] pngBytes) {
        if (isInvalid(data) || pngBytes == null || pngBytes.length == 0) {
            return;
        }

        cache.set(key(data), pngBytes, TTL);
    }

    private static boolean isInvalid(@Nullable ScheduleData data) {
        return data == null
                || data.publishedAt() == null
                || data.date() == null
                || data.group() == null
                || data.locale() == null;
    }

    private static String key(ScheduleData data) {
        return KEY_PREFIX
                + data.publishedAt().toEpochMilli() + ":"
                + data.date() + ":"
                + data.group() + ":"
                + data.locale();
    }
}
