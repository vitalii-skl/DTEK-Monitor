package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.core.mapper.ScheduleResponseMapper;
import dev.vitalii.dtekscraper.core.service.ScheduleService;
import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/v1/outages/schedules")
@RestController
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final ScheduleResponseMapper scheduleResponseMapper;


    @GetMapping
    public ResponseEntity<ScheduleResponse> getActiveSchedule(
            @RequestParam(required = false) String group) {
        return scheduleService.getActiveSchedule(group)
                .map(scheduleResponseMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
