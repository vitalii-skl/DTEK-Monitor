package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.cache.ScheduleCache;
import dev.vitalii.dtekmonitor.core.config.RedisCacheConfig;
import dev.vitalii.dtekmonitor.core.model.Day;
import dev.vitalii.dtekmonitor.core.model.OutageGroup;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class GroupService {

    private final ScheduleCache scheduleCache;


    @Cacheable(
            cacheNames = RedisCacheConfig.GROUPS_CACHE,
            key = "'all'",
            unless = "#result.isEmpty()"
    )
    public List<OutageGroup> getActiveGroups() {
        return scheduleCache.getActiveSchedule()
                .map(Schedule::days)
                .orElse(List.of())
                .stream()
                .filter(day -> day.groups() != null)
                .flatMap(day -> day.groups().stream())
                .map(Day.Group::name)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .map(OutageGroup::new)
                .toList();
    }
}
