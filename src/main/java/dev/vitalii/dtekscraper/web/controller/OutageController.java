package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.core.service.OutageService;
import dev.vitalii.dtekscraper.web.dto.request.StreetSearchRequest;
import dev.vitalii.dtekscraper.web.dto.response.StreetPageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
