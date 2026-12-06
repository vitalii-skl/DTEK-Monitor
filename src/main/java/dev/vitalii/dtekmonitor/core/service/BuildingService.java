package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.cache.StreetBuildingsCache;
import dev.vitalii.dtekmonitor.core.entity.Street;
import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import dev.vitalii.dtekmonitor.integration.DtekMonitorService;
import dev.vitalii.dtekmonitor.integration.dto.HomeNumRequest;
import dev.vitalii.dtekmonitor.integration.dto.HomeNumResponse;
import dev.vitalii.dtekmonitor.integration.exception.DtekException;
import dev.vitalii.dtekmonitor.integration.mapper.DtekBuildingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class BuildingService {

    private final DtekMonitorService monitorService;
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
        final HomeNumResponse response = monitorService.getHomeNum(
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
