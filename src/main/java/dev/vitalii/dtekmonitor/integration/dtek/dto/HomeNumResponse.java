package dev.vitalii.dtekmonitor.integration.dtek.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record HomeNumResponse(
        Boolean result,
        Boolean showCurOutageParam,
        Boolean showCurSchedule,
        Boolean showTableSchedule,
        Boolean showTablePlan,
        Boolean showTableFact,
        Boolean showUserGroup,
        String updateTimestamp,
        Map<String, Datum> data,
        Fact fact,
        Preset preset
) {
    public record Datum(
            @JsonProperty("sub_type") String subType,
            @JsonProperty("start_date") String startDate,
            @JsonProperty("end_date") String endDate,
            String type,
            @JsonProperty("sub_type_reason") List<String> subTypeReason,
            Object voluntarily,
            Object cek
    ) {
    }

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
