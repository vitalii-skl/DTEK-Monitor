package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.model.StreetActiveOutages;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Component
public class StreetActiveOutagesCache {

    private static final String KEY_PREFIX = RedisCacheSupport.KEY_PREFIX + "outages:street:";

    private final RedisCacheSupport cache;


    public Optional<StreetActiveOutages> get(@Nullable Long streetId) {
        if (streetId == null) {
            return Optional.empty();
        }

        return cache.get(key(streetId), StreetActiveOutages.class);
    }

    public void put(@Nullable Long streetId, @Nullable StreetActiveOutages streetActiveOutages) {
        if (streetId != null
                && streetActiveOutages != null
                && streetActiveOutages.reportedAt() != null) {
            cache.set(key(streetId), streetActiveOutages, null);
        }
    }

    public void evictExcept(@Nullable Set<Long> streetIds) {
        final boolean evictAll = streetIds == null || streetIds.isEmpty();

        final List<String> keysToDelete = cache.scanKeys(KEY_PREFIX + "*")
                .stream()
                .filter(foundKey -> evictAll || !isRetained(foundKey, streetIds))
                .toList();

        cache.delete(keysToDelete);
    }

    private static boolean isRetained(String key, Set<Long> streetIds) {
        final String suffix = key.substring(KEY_PREFIX.length());

        try {
            return streetIds.contains(Long.parseLong(suffix));
        } catch (NumberFormatException _) {
            return false;
        }
    }

    private static String key(Long streetId) {
        return KEY_PREFIX + streetId;
    }
}
