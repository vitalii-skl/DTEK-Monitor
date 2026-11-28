package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.Street;
import dev.vitalii.dtekscraper.core.model.StreetBuildings;
import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.HomeNumRequest;
import dev.vitalii.dtekscraper.integration.dto.HomeNumResponse;
import dev.vitalii.dtekscraper.integration.mapper.DtekBuildingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class BuildingService {

    private final DtekScraperService scraperService;
    private final StreetService streetService;
    private final DtekBuildingMapper dtekBuildingMapper;


    public StreetBuildings findBuildingNumbers(Long streetId) {
        final Street street = streetService.findById(streetId);

        final HomeNumResponse response = scraperService.getHomeNum(
                HomeNumRequest.forStreet(street.getName())
        );

        return dtekBuildingMapper.toModel(street.getName(), response);
    }
}
