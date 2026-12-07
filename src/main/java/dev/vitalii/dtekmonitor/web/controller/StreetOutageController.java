package dev.vitalii.dtekmonitor.web.controller;

import dev.vitalii.dtekmonitor.core.service.BuildingService;
import dev.vitalii.dtekmonitor.web.dto.response.BuildingActiveOutageResponse;
import dev.vitalii.dtekmonitor.web.dto.response.StreetActiveOutagesResponse;
import dev.vitalii.dtekmonitor.web.mapper.OutageWebMapper;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("/api/v1/streets/{streetId}/outages")
@RestController
public class StreetOutageController {

    private final BuildingService buildingService;
    private final OutageWebMapper outageWebMapper;


    @GetMapping
    public StreetActiveOutagesResponse getStreetOutages(
            @PathVariable Long streetId) {
        return outageWebMapper.toResponse(
                buildingService.getStreetActiveOutages(streetId)
        );
    }

    @GetMapping("/buildings")
    public BuildingActiveOutageResponse getBuildingOutage(
            @PathVariable Long streetId,
            @NotBlank @RequestParam String number) {
        return outageWebMapper.toResponse(
                buildingService.getBuildingActiveOutage(streetId, number.trim())
        );
    }
}
