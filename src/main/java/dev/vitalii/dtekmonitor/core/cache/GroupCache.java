package dev.vitalii.dtekmonitor.core.cache;

import dev.vitalii.dtekmonitor.core.config.RedisCacheConfig;
import dev.vitalii.dtekmonitor.core.model.OutageGroup;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GroupCache {

    @CachePut(
            cacheNames = RedisCacheConfig.GROUPS_CACHE,
            key = "'all'"
    )
    public List<OutageGroup> set(List<OutageGroup> groups) {
        return groups != null
                ? List.copyOf(groups)
                : List.of();
    }

    @Cacheable(
            cacheNames = RedisCacheConfig.GROUPS_CACHE,
            key = "'all'",
            unless = "#result.isEmpty()"
    )
    public List<OutageGroup> get() {
        return List.of();
    }
}
