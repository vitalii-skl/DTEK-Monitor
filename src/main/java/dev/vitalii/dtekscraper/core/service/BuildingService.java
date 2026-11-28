package dev.vitalii.dtekscraper.core.service;

import dev.vitalii.dtekscraper.core.entity.Street;
import dev.vitalii.dtekscraper.core.model.StreetBuildings;
import dev.vitalii.dtekscraper.core.util.BuildingNumberComparator;
import dev.vitalii.dtekscraper.integration.DtekScraperService;
import dev.vitalii.dtekscraper.integration.dto.HomeNumRequest;
import dev.vitalii.dtekscraper.integration.dto.HomeNumResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
@Service
public class BuildingService {

    private final DtekScraperService scraperService;
    private final StreetService streetService;


    public StreetBuildings findBuildingNumbers(Long streetId) {
        final Street street = streetService.findById(streetId);

        final HomeNumResponse response = scraperService.getHomeNum(composeDtekRequest(street));

        return new StreetBuildings(street.getName(), gatherBuildingNumbers(response));
    }

    private HomeNumRequest composeDtekRequest(Street street) {
        return HomeNumRequest.forStreet(street.getName());
    }

    private List<String> gatherBuildingNumbers(HomeNumResponse response) {
        if (response == null || response.data() == null) {
            return List.of();
        }
        return response.data()
                .keySet()
                .stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(number -> !number.isBlank())
                .sorted(BuildingNumberComparator.INSTANCE)
                .toList();
    }
}
