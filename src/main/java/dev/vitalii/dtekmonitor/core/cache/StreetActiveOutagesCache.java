package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.model.StreetActiveOutages;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class StreetActiveOutagesCache {

    private final ConcurrentMap<Long, StreetActiveOutages> cache = new ConcurrentHashMap<>();


    public Optional<StreetActiveOutages> get(Long streetId) {
        if (streetId == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(cache.get(streetId));
    }

    public void put(Long streetId, StreetActiveOutages streetActiveOutages) {
        if (streetId != null
                && streetActiveOutages != null) {
            cache.put(streetId, streetActiveOutages);
        }
    }

    public void evictExcept(Set<Long> streetIds) {
        if (streetIds == null || streetIds.isEmpty()) {
            cache.clear();
            return;
        }
        cache.keySet().retainAll(streetIds);
    }
}
