package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.config.RedisCacheConfig;
import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StreetBuildingsCache {

    @Cacheable(
            cacheNames = RedisCacheConfig.STREET_BUILDINGS_CACHE,
            key = "#streetId",
            condition = "#streetId != null",
            unless = "#result == null"
    )
    public Optional<StreetBuildings> get(@Nullable Long streetId) {
        return Optional.empty();
    }

    @Nullable
    @CachePut(
            cacheNames = RedisCacheConfig.STREET_BUILDINGS_CACHE,
            key = "#streetId",
            condition = "#streetId != null && #streetBuildings != null"
    )
    public StreetBuildings put(@Nullable Long streetId, @Nullable StreetBuildings streetBuildings) {
        return streetBuildings;
    }
}
