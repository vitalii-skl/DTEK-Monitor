package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.core.service.OutageService;
import dev.vitalii.dtekscraper.web.dto.request.StreetSearchRequest;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse;
import dev.vitalii.dtekscraper.web.dto.response.StreetPageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RequiredArgsConstructor
@RequestMapping("/api/v1/outages")
@RestController
public class OutageController {

    private final OutageService outageService;


    @GetMapping("/streets")
    public StreetPageResponse streets(
            @Valid @ModelAttribute StreetSearchRequest request) {
        return StreetPageResponse.from(
                outageService.streets(request.query(), request.toPageable())
        );
    }

    @GetMapping("/schedules")
    public ResponseEntity<OutageScheduleResponse> schedules(
            @RequestParam(required = false) Instant since) {
        final OutageScheduleResponse response = outageService.schedules(since);

        if (response == null || response.updatedAt() == null) {
            return ResponseEntity.noContent().build();
        }

        if (since == null || !since.equals(response.updatedAt())) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.noContent().build();
    }
}
