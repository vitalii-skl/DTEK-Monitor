package dev.vitalii.dtekscraper.core.util;

import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class GroupScheduleComparator implements Comparator<ScheduleResponse.Group> {

    private static final Map<String, Integer> ORDER_MAP = IntStream.range(0, DtekConstants.GROUPS_PREDEFINED_ORDER.size())
            .boxed()
            .collect(Collectors.toMap(DtekConstants.GROUPS_PREDEFINED_ORDER::get, i -> i));

    public static final GroupScheduleComparator INSTANCE = new GroupScheduleComparator();


    @Override
    public int compare(
            ScheduleResponse.Group lhsDto,
            ScheduleResponse.Group rhsDto) {
        return Integer.compare(
                ORDER_MAP.getOrDefault(lhsDto.name(), Integer.MAX_VALUE),
                ORDER_MAP.getOrDefault(rhsDto.name(), Integer.MAX_VALUE));
    }
}
