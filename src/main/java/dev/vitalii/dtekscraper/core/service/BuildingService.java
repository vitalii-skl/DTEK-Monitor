package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.cache.StreetBuildingsCache;
import dev.vitalii.dtekscraper.core.entity.Street;
import dev.vitalii.dtekscraper.core.model.StreetBuildings;
import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.HomeNumRequest;
import dev.vitalii.dtekscraper.integration.dto.HomeNumResponse;
import dev.vitalii.dtekscraper.integration.exception.DtekException;
import dev.vitalii.dtekscraper.integration.mapper.DtekBuildingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class BuildingService {

    private final DtekScraperService scraperService;
    private final StreetService streetService;
    private final DtekBuildingMapper dtekBuildingMapper;
    private final StreetBuildingsCache streetBuildingsCache;


    public StreetBuildings getStreetBuildings(Long streetId) {
        return streetBuildingsCache.get(streetId)
                .orElseGet(() -> fetchAndCache(streetService.findById(streetId)));
    }

    public StreetBuildings getStreetBuildings(Street street) {
        return streetBuildingsCache.get(street.getId())
                .orElseGet(() -> fetchAndCache(street));
    }

    private StreetBuildings fetchAndCache(Street street) {
        final HomeNumResponse response = scraperService.getHomeNum(
                HomeNumRequest.forStreet(street.getName())
        );

        validateResponse(response, street.getName());

        final StreetBuildings streetBuildings = dtekBuildingMapper.toModel(street.getName(), response);

        if (shouldCache(streetBuildings)) {
            streetBuildingsCache.put(street.getId(), streetBuildings);
        }

        return streetBuildings;
    }

    private static void validateResponse(HomeNumResponse response, String streetName) {
        if (response == null
                || Boolean.FALSE.equals(response.result())
                || response.data() == null
                || response.data().isEmpty()) {
            throw new DtekException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unexpected empty or failed DTEK response for street: " + streetName
            );
        }
    }

    private boolean shouldCache(StreetBuildings streetBuildings) {
        return streetBuildings != null
                && streetBuildings.buildings() != null
                && !streetBuildings.buildings().isEmpty();
    }
}
