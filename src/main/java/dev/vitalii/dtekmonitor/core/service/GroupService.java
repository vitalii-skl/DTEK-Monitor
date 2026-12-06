package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.cache.GroupCache;
import dev.vitalii.dtekmonitor.core.cache.ScheduleCache;
import dev.vitalii.dtekmonitor.core.model.Day;
import dev.vitalii.dtekmonitor.core.model.OutageGroup;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class GroupService {

    private final GroupCache groupCache;
    private final ScheduleCache scheduleCache;


    public List<OutageGroup> getActiveGroups() {
        return Optional.ofNullable(groupCache.get())
                .filter(groups -> !groups.isEmpty())
                .orElseGet(this::extractAndCacheFromSchedule);
    }

    private List<OutageGroup> extractAndCacheFromSchedule() {
        final List<OutageGroup> groups = scheduleCache.getActiveSchedule()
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

        if (!groups.isEmpty()) {
            groupCache.set(groups);
        }

        return groups;
    }
}
