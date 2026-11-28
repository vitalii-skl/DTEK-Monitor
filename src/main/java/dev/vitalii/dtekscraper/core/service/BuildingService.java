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

@RequiredArgsConstructor
@Service
public class BuildingService {

    private final DtekScraperService scraperService;
    private final StreetService streetService;


    public StreetBuildings findBuildingNumbers(Long streetId) {
        final Street street = streetService.findById(streetId);

        final HomeNumResponse response = scraperService.getHomeNum(new HomeNumRequest(street.getName(), null, null));

        final List<String> buildingNumbers = response.data()
                .keySet()
                .stream()
                .sorted(BuildingNumberComparator.INSTANCE)
                .toList();

        return new StreetBuildings(street.getName(), buildingNumbers);
    }
}
