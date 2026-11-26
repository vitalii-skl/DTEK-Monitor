package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;
import dev.vitalii.dtekscraper.core.model.Day;
import dev.vitalii.dtekscraper.core.model.Schedule;
import dev.vitalii.dtekscraper.core.util.DtekConstants;
import dev.vitalii.dtekscraper.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekscraper.core.util.GroupScheduleComparator;
import dev.vitalii.dtekscraper.integration.dto.CheckDisconUpdateResponse;
import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;
import org.mapstruct.Mapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Mapper
public interface ScheduleMapper {

    ScheduleResponse toResponse(Schedule schedule);

    default Schedule toModel(CheckDisconUpdateResponse response) {
        if (response == null
                || response.result() == Boolean.FALSE
                || response.fact() == null) {
            return new Schedule(null, null);
        }

        final Instant publishedAt = DtekDateTimeConverter.toInstant(response.fact().update());

        final Map<String, Map<String, Map<String, String>>> rawData = response.fact().data();

        if (rawData == null) {
            return new Schedule(publishedAt, List.of());
        }

        final List<Day> days = new ArrayList<>();

        rawData.forEach((timestampKey, groupsMap) -> {
            final LocalDate date = parseDtekTimestamp(timestampKey);

            final List<Day.Group> groupSchedules = new ArrayList<>();

            groupsMap.forEach((groupName, hoursMap) -> {
                groupSchedules.add(group(groupName, hoursMap));
            });

            groupSchedules.sort(GroupScheduleComparator.INSTANCE);

            days.add(new Day(date, groupSchedules));
        });

        days.sort(Comparator.comparing(Day::date));

        return new Schedule(publishedAt, days);
    }

    private Day.Group group(String name, Map<String, String> hours) {
        final Map<String, PowerStatus> slots = new LinkedHashMap<>();

        for (int i = 1; i <= 24; i++) {
            slots.put(
                    String.format("%02d:00", i - 1),
                    PowerStatus.fromDtekValue(hours.get(String.valueOf(i)))
            );
        }

        return new Day.Group(name, slots);
    }

    private LocalDate parseDtekTimestamp(String timestampString) {
        return Instant
                .ofEpochSecond(Long.parseLong(timestampString))
                .atZone(DtekConstants.KYIV_ZONE)
                .toLocalDate();
    }
}
