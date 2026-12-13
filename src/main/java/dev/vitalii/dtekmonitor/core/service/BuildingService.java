package dev.vitalii.dtekmonitor.core.service;

import dev.vitalii.dtekmonitor.core.cache.StreetActiveOutagesCache;
import dev.vitalii.dtekmonitor.core.cache.StreetBuildingsCache;
import dev.vitalii.dtekmonitor.core.entity.Street;
import dev.vitalii.dtekmonitor.core.exception.BuildingNotFoundException;
import dev.vitalii.dtekmonitor.core.model.*;
import dev.vitalii.dtekmonitor.integration.dtek.DtekMonitorService;
import dev.vitalii.dtekmonitor.integration.dtek.dto.HomeNumRequest;
import dev.vitalii.dtekmonitor.integration.dtek.dto.HomeNumResponse;
import dev.vitalii.dtekmonitor.integration.dtek.exception.DtekException;
import dev.vitalii.dtekmonitor.integration.dtek.mapper.DtekActiveOutagesMapper;
import dev.vitalii.dtekmonitor.integration.dtek.mapper.DtekBuildingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class BuildingService {

    private final DtekMonitorService monitorService;
    private final StreetService streetService;
    private final DtekBuildingMapper dtekBuildingMapper;
    private final StreetBuildingsCache streetBuildingsCache;
    private final StreetActiveOutagesCache streetActiveOutagesCache;
    private final DtekActiveOutagesMapper dtekActiveOutagesMapper;
    private final OutageNotificationService outageNotificationService;


    public StreetBuildings getStreetBuildings(Long streetId) {
        return streetBuildingsCache.get(streetId)
                .orElseGet(() -> fetchAndCache(streetService.findById(streetId)).buildings());
    }

    public StreetBuildings getStreetBuildings(Street street) {
        return streetBuildingsCache.get(street.getId())
                .orElseGet(() -> fetchAndCache(street).buildings());
    }

    public StreetActiveOutages getStreetActiveOutages(Long streetId) {
        return streetActiveOutagesCache.get(streetId)
                .orElseGet(() -> fetchAndCache(streetService.findById(streetId)).activeOutages());
    }

    public BuildingActiveOutage getBuildingActiveOutage(Long streetId, String buildingNumber) {
        final StreetActiveOutages activeOutages = getStreetActiveOutages(streetId);

        final StreetBuildings buildings = getStreetBuildings(streetId);
        if (buildings.findBuilding(buildingNumber).isEmpty()) {
            throw new BuildingNotFoundException(buildingNumber);
        }

        final OutageDetail detail = activeOutages.findByBuildingNumber(buildingNumber)
                .orElse(null);

        return new BuildingActiveOutage(
                activeOutages.streetName(),
                new OutageBuilding(
                        buildingNumber,
                        detail
                ),
                activeOutages.reportedAt()
        );
    }

    public void refreshStreet(Street street) {
        final Optional<StreetActiveOutages> previous = streetActiveOutagesCache.get(street.getId());
        final StreetData fetched = fetch(street);

        cacheBuildings(street.getId(), fetched.buildings());

        if (previous.isPresent()
                && fetched.activeOutages() != null
                && fetched.activeOutages().reportedAt() != null) {
            outageNotificationService.enqueueOutageChanges(street.getId(), previous.get(), fetched.activeOutages());
        }

        if (fetched.activeOutages() != null
                && fetched.activeOutages().reportedAt() != null) {
            streetActiveOutagesCache.put(street.getId(), fetched.activeOutages());
        }
    }

    public void evictUnmonitoredOutages(Set<Long> monitoredStreetIds) {
        streetActiveOutagesCache.evictExcept(monitoredStreetIds);
    }

    private StreetData fetchAndCache(Street street) {
        final StreetData fetched = fetch(street);

        cacheBuildings(street.getId(), fetched.buildings());

        if (fetched.activeOutages() != null) {
            streetActiveOutagesCache.put(street.getId(), fetched.activeOutages());
        }

        return fetched;
    }

    private StreetData fetch(Street street) {
        final HomeNumResponse response = monitorService.getHomeNum(
                HomeNumRequest.forStreet(street.getName())
        );

        validateResponse(response, street.getName());

        final StreetBuildings streetBuildings = dtekBuildingMapper.toModel(street.getName(), response);
        final StreetActiveOutages activeOutages = dtekActiveOutagesMapper.toModel(street.getName(), response);

        return new StreetData(streetBuildings, activeOutages);
    }

    private void cacheBuildings(Long streetId, StreetBuildings streetBuildings) {
        if (shouldCache(streetBuildings)) {
            streetBuildingsCache.put(streetId, streetBuildings);
        }
    }

    private static void validateResponse(HomeNumResponse response, String streetName) {
        if (response == null
                || !Boolean.TRUE.equals(response.result())
                || response.updateTimestamp() == null
                || response.updateTimestamp().isBlank()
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

    private record StreetData(
            StreetBuildings buildings,
            StreetActiveOutages activeOutages
    ) {
    }
}
