package dev.vitalii.dtekscraper.web.controller;

import dev.vitalii.dtekscraper.web.mapper.StreetBuildingsWebMapper;
import dev.vitalii.dtekscraper.core.service.BuildingService;
import dev.vitalii.dtekscraper.web.dto.response.StreetBuildingsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/v1/outages/buildings")
@RestController
public class BuildingController {

    private final BuildingService buildingService;
    private final StreetBuildingsWebMapper streetBuildingsWebMapper;


    @GetMapping
    public StreetBuildingsResponse findBuildings(@RequestParam Long streetId) {
        return streetBuildingsWebMapper.toResponse(
                buildingService.findBuildingNumbers(streetId)
        );
    }
}
