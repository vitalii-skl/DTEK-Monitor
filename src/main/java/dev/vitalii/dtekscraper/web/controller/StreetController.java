package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.core.service.StreetService;
import dev.vitalii.dtekscraper.web.dto.request.StreetSearchRequest;
import dev.vitalii.dtekscraper.web.dto.response.PageResponse;
import dev.vitalii.dtekscraper.web.dto.response.StreetResponse;
import dev.vitalii.dtekscraper.web.mapper.StreetWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/v1/outages/streets")
@RestController
public class StreetController {

    private final StreetService streetService;
    private final StreetWebMapper streetWebMapper;


    @GetMapping
    public PageResponse<StreetResponse> findActiveStreets(
            @Valid @ModelAttribute StreetSearchRequest request) {
        return streetWebMapper.toPageResponse(
                streetService.findActive(request.query(), request.toPageable())
        );
    }
}
