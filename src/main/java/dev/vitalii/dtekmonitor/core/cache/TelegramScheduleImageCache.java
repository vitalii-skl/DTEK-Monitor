package dev.vitalii.dtekmonitor.core.cache;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class TelegramScheduleImageCache {

    private static final String KEY_PREFIX = RedisCacheSupport.KEY_PREFIX + "tg:schedule-img:";
    private static final Duration TTL = Duration.ofHours(24);

    private final RedisCacheSupport cache;


    public Optional<String> get(
            @Nullable Instant publishedAt,
            @Nullable LocalDate date,
            @Nullable String group,
            @Nullable String locale) {
        if (publishedAt == null || date == null || group == null || locale == null) {
            return Optional.empty();
        }

        return cache.get(key(publishedAt, date, group, locale), String.class);
    }

    public void put(
            @Nullable Instant publishedAt,
            @Nullable LocalDate date,
            @Nullable String group,
            @Nullable String locale,
            @Nullable String fileId) {
        if (publishedAt == null
                || date == null
                || group == null
                || locale == null
                || fileId == null
                || fileId.isBlank()) {
            return;
        }

        cache.set(key(publishedAt, date, group, locale), fileId, TTL);
    }

    private static String key(Instant publishedAt, LocalDate date, String group, String locale) {
        return KEY_PREFIX
                + publishedAt.toEpochMilli() + ":"
                + date + ":"
                + group + ":"
                + locale;
    }
}
