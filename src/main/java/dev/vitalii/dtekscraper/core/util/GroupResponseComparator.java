package dev.vitalii.dtekscraper.core.util;

import dev.vitalii.dtekscraper.web.dto.response.GroupResponse;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class GroupResponseComparator implements Comparator<GroupResponse> {

    private static final Map<String, Integer> ORDER_MAP = IntStream.range(0, DtekConstants.GROUPS_PREDEFINED_ORDER.size())
            .boxed()
            .collect(Collectors.toMap(DtekConstants.GROUPS_PREDEFINED_ORDER::get, i -> i));

    public static final GroupResponseComparator INSTANCE = new GroupResponseComparator();


    @Override
    public int compare(GroupResponse lhs, GroupResponse rhs) {
        return Integer.compare(
                ORDER_MAP.get(lhs.name()),
                ORDER_MAP.get(rhs.name())
        );
    }
}
