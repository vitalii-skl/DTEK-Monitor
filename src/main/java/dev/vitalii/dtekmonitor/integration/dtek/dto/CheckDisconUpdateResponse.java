package dev.vitalii.dtekmonitor.integration.dtek.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record CheckDisconUpdateResponse(
        Boolean result,
        Fact fact,
        Preset preset,
        Boolean showTableSchedule,
        Boolean showUserGroup
) {
    public record Fact(
            Map<String, Map<String, Map<String, String>>> data,
            String update,
            Integer today
    ) {
    }

    public record Preset(
            Map<String, String> days,
            @JsonProperty("days_mini") Map<String, String> daysMini,
            @JsonProperty("sch_names") Map<String, String> schNames,
            @JsonProperty("time_zone") Map<String, List<String>> timeZone,
            @JsonProperty("time_type") Map<String, String> timeType,
            Map<String, Map<String, Map<String, String>>> data,
            String updateFact
    ) {
    }
}
