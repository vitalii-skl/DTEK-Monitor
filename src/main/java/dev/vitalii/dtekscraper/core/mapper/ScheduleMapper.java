package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;
import dev.vitalii.dtekscraper.core.util.DtekConstants;
import dev.vitalii.dtekscraper.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekscraper.core.util.GroupScheduleComparator;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateResponse;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import org.mapstruct.Mapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Mapper
public interface ScheduleMapper {

    default OutageScheduleResponse toWebDto(CheckDisconUpdateResponse response) {
        if (response == null
                || response.result() == Boolean.FALSE
                || response.fact() == null) {
            return new OutageScheduleResponse(null, List.of());
        }

        final Instant publishedAt = DtekDateTimeConverter.toInstant(response.fact().update());

        final Map<String, Map<String, Map<String, String>>> rawData = response.fact().data();

        if (rawData == null) {
            return new OutageScheduleResponse(null, List.of());
        }

        final List<OutageScheduleResponse.DailyScheduleDto> dailySchedules = new ArrayList<>();

        rawData.forEach((timestampKey, groupsMap) -> {
            final LocalDate date = parseDtekTimestamp(timestampKey);

            final List<OutageScheduleResponse.GroupScheduleDto> groupSchedules = new ArrayList<>();

            groupsMap.forEach((groupName, hoursMap) -> {
                groupSchedules.add(mapGroupSchedule(groupName, hoursMap));
            });

            groupSchedules.sort(GroupScheduleComparator.INSTANCE);

            dailySchedules.add(new OutageScheduleResponse.DailyScheduleDto(date, groupSchedules));
        });

        dailySchedules.sort(Comparator.comparing(OutageScheduleResponse.DailyScheduleDto::date));

        return new OutageScheduleResponse(publishedAt, dailySchedules);
    }

    private OutageScheduleResponse.GroupScheduleDto mapGroupSchedule(String groupName, Map<String, String> hoursMap) {
        final Map<String, PowerStatus> schedule = new LinkedHashMap<>();

        for (int i = 1; i <= 24; i++) {
            final String rawHour = String.valueOf(i);
            final String rawStatus = hoursMap.get(rawHour);

            if (rawStatus != null) {
                final String timeKey = String.format("%02d:00", i - 1);
                schedule.put(timeKey, PowerStatus.fromDtekValue(rawStatus));
            }
        }

        return new OutageScheduleResponse.GroupScheduleDto(groupName, schedule);
    }

    private LocalDate parseDtekTimestamp(String timestampString) {
        return Instant
                .ofEpochSecond(Long.parseLong(timestampString))
                .atZone(DtekConstants.KYIV_ZONE)
                .toLocalDate();
    }
}
