package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.model.StreetActiveOutages;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Component
public class StreetActiveOutagesCache {

    private static final String PREFIX = RedisCacheSupport.KEY_PREFIX + "outages:street:";

    private final RedisCacheSupport cache;
    private final StringRedisTemplate redisTemplate;


    public Optional<StreetActiveOutages> get(@Nullable Long streetId) {
        if (streetId == null) {
            return Optional.empty();
        }

        return cache.get(key(streetId), StreetActiveOutages.class);
    }

    public void put(@Nullable Long streetId, @Nullable StreetActiveOutages streetActiveOutages) {
        if (streetId != null
                && streetActiveOutages != null) {
            cache.set(key(streetId), streetActiveOutages, null);
        }
    }

    public void evictExcept(@Nullable Set<Long> streetIds) {
        final Set<String> keysToDelete = new HashSet<>();
        final ScanOptions options = ScanOptions.scanOptions()
                .match(PREFIX + "*")
                .count(100)
                .build();

        try (Cursor<String> cursor = redisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                final String foundKey = cursor.next();

                if (streetIds == null || streetIds.isEmpty() || !isRetained(foundKey, streetIds)) {
                    keysToDelete.add(foundKey);
                }
            }
        }

        if (!keysToDelete.isEmpty()) {
            redisTemplate.delete(keysToDelete);
        }
    }

    private static boolean isRetained(String key, Set<Long> streetIds) {
        final String suffix = key.substring(PREFIX.length());

        try {
            return streetIds.contains(Long.parseLong(suffix));
        } catch (NumberFormatException _) {
            return false;
        }
    }

    private static String key(Long streetId) {
        return PREFIX + streetId;
    }
}
