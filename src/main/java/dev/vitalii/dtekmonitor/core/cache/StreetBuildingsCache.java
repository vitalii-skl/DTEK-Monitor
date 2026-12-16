package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class StreetBuildingsCache {

    private static final String KEY_PREFIX = RedisCacheSupport.KEY_PREFIX + "street-buildings:";
    private static final Duration TTL = Duration.ofHours(24);

    private final RedisCacheSupport cache;


    public Optional<StreetBuildings> get(@Nullable Long streetId) {
        if (streetId == null) {
            return Optional.empty();
        }

        return cache.get(key(streetId), StreetBuildings.class);
    }

    public void put(@Nullable Long streetId, @Nullable StreetBuildings streetBuildings) {
        if (streetId == null
                || streetBuildings == null
                || streetBuildings.buildings() == null
                || streetBuildings.buildings().isEmpty()) {
            return;
        }

        cache.set(key(streetId), streetBuildings, TTL);
    }

    private static String key(Long streetId) {
        return KEY_PREFIX + streetId;
    }
}
