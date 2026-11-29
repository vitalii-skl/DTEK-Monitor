package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.StreetBuildingsCache;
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
    private final StreetBuildingsCache streetBuildingsCache;


    public StreetBuildings findBuildingNumbers(Long streetId) {
        return streetBuildingsCache.get(streetId)
                .orElseGet(() -> fetchAndCache(streetId));
    }

    private StreetBuildings fetchAndCache(Long streetId) {
        final Street street = streetService.findById(streetId);

        final HomeNumResponse response = scraperService.getHomeNum(
                HomeNumRequest.forStreet(street.getName())
        );

        final StreetBuildings streetBuildings = dtekBuildingMapper.toModel(street.getName(), response);

        if (shouldCache(streetId, streetBuildings)) {
            streetBuildingsCache.put(streetId, streetBuildings);
        }

        return streetBuildings;
    }

    private boolean shouldCache(Long streetId, StreetBuildings streetBuildings) {
        if (streetBuildings == null
                || streetBuildings.buildingNumbers() == null
                || streetBuildings.buildingNumbers().isEmpty()) {
            return false;
        }

        return streetBuildingsCache.get(streetId)
                .map(cached -> !streetBuildings.equals(cached))
                .orElse(true);
    }
}
