package dev.vitalii.dtekscraper.core.util;

import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class GroupScheduleComparator implements Comparator<OutageScheduleResponse.GroupScheduleDto> {

    private static final List<String> PREDEFINED_ORDER = List.of(
            "GPV1.1", "GPV1.2", "GPV2.1", "GPV2.2", "GPV3.1", "GPV3.2", "GPV4.1", "GPV4.2", "GPV5.1", "GPV5.2",
            "GPV6.1", "GPV6.2", "GPV7.1", "GPV7.2", "GPV8.1", "GPV8.2", "GPV9.1", "GPV9.2", "GPV10.1", "GPV10.2",
            "GPV11.1", "GPV11.2", "GPV12.1", "GPV12.2", "GPV13.1", "GPV13.2", "GPV14.1", "GPV14.2", "GPV15.1", "GPV15.2",
            "GPV16.1", "GPV16.2", "GPV17.1", "GPV17.2", "GPV18.1", "GPV18.2", "GPV19.1", "GPV19.2", "GPV20.1", "GPV20.2",
            "GPV21.1", "GPV21.2", "GPV22.1", "GPV22.2", "GPV23.1", "GPV23.2", "GPV24.1", "GPV24.2", "GPV25.1", "GPV25.2",
            "GPV26.1", "GPV26.2", "GPV27.1", "GPV27.2", "GPV28.1", "GPV28.2", "GPV29.1", "GPV29.2", "GPV30.1", "GPV30.2",
            "GPV31.1", "GPV31.2", "GPV32.1", "GPV32.2", "GPV33.1", "GPV33.2", "GPV34.1", "GPV34.2", "GPV35.1", "GPV35.2",
            "GPV36.1", "GPV36.2", "GPV37.1", "GPV37.2", "GPV38.1", "GPV38.2", "GPV39.1", "GPV39.2", "GPV40.1", "GPV40.2",
            "GPV41.1", "GPV41.2", "GPV42.1", "GPV42.2", "GPV43.1", "GPV43.2", "GPV44.1", "GPV44.2", "GPV45.1", "GPV45.2",
            "GPV46.1", "GPV46.2", "GPV47.1", "GPV47.2", "GPV48.1", "GPV48.2", "GPV49.1", "GPV49.2", "GPV50.1", "GPV50.2",
            "GPV51.1", "GPV51.2", "GPV52.1", "GPV52.2", "GPV53.1", "GPV53.2", "GPV54.1", "GPV54.2", "GPV55.1", "GPV55.2",
            "GPV56.1", "GPV56.2", "GPV57.1", "GPV57.2", "GPV58.1", "GPV58.2", "GPV59.1", "GPV59.2", "GPV60.1", "GPV60.2"
    );

    private static final Map<String, Integer> ORDER_MAP = IntStream.range(0, PREDEFINED_ORDER.size())
            .boxed()
            .collect(Collectors.toMap(PREDEFINED_ORDER::get, i -> i));

    public static final GroupScheduleComparator INSTANCE = new GroupScheduleComparator();


    @Override
    public int compare(
            OutageScheduleResponse.GroupScheduleDto lhsDto,
            OutageScheduleResponse.GroupScheduleDto rhsDto) {
        return Integer.compare(
                ORDER_MAP.getOrDefault(lhsDto.name(), Integer.MAX_VALUE),
                ORDER_MAP.getOrDefault(rhsDto.name(), Integer.MAX_VALUE));
    }
}
