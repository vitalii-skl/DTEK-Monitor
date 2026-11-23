package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.core.service.ScheduleService;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/v1/outages/schedules")
@RestController
public class ScheduleController {

    private final ScheduleService scheduleService;


    @GetMapping
    public ResponseEntity<OutageScheduleResponse> schedules() {
        final OutageScheduleResponse response = scheduleService.schedules();

        if (response == null || response.publishedAt() == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(response);
    }
}
