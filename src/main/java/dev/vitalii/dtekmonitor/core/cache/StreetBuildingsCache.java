package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class StreetBuildingsCache {

    private final ConcurrentMap<Long, StreetBuildings> cache = new ConcurrentHashMap<>();


    public Optional<StreetBuildings> get(Long streetId) {
        if (streetId == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(cache.get(streetId));
    }

    public void put(Long streetId, StreetBuildings streetBuildings) {
        if (streetId != null
                && streetBuildings != null) {
            cache.put(streetId, streetBuildings);
        }
    }

}
