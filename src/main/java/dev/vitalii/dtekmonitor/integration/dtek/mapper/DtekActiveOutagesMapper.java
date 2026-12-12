package dev.vitalii.dtekmonitor.integration.dtek.mapper;

import dev.vitalii.dtekmonitor.core.model.OutageBuilding;
import dev.vitalii.dtekmonitor.core.model.OutageDetail;
import dev.vitalii.dtekmonitor.core.model.StreetActiveOutages;
import dev.vitalii.dtekmonitor.core.util.BuildingNumberComparator;
import dev.vitalii.dtekmonitor.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekmonitor.integration.dtek.dto.HomeNumResponse;
import org.mapstruct.Mapper;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Mapper
public interface DtekActiveOutagesMapper {

    default StreetActiveOutages toModel(String streetName, HomeNumResponse response) {
        if (streetName == null || !hasRequiredDetails(response)) {
            return null;
        }

        final List<OutageBuilding> buildings = response.data().entrySet()
                .stream()
                .filter(entry -> hasActiveOutage(entry.getValue()))
                .sorted(Map.Entry.comparingByKey(BuildingNumberComparator.INSTANCE))
                .map(DtekActiveOutagesMapper::toBuilding)
                .toList();

        return new StreetActiveOutages(
                streetName,
                buildings,
                DtekDateTimeConverter.fromTimeDate(response.updateTimestamp())
        );
    }

    private static boolean hasRequiredDetails(HomeNumResponse response) {
        return response != null
                && Boolean.TRUE.equals(response.result())
                && isNotBlank(response.updateTimestamp())
                && response.data() != null
                && !response.data().isEmpty();
    }

    private static boolean hasActiveOutage(HomeNumResponse.Datum datum) {
        return datum != null
                &&
                (
                        isNotBlank(datum.subType())
                                || isNotBlank(datum.startDate())
                                || isNotBlank(datum.endDate())
                );
    }

    private static OutageBuilding toBuilding(
            Map.Entry<String, HomeNumResponse.Datum> entry) {
        final HomeNumResponse.Datum datum = entry.getValue();

        final String buildingNumber = entry.getKey();
        final String outageDescription = blankToNull(datum.subType());
        final Instant startedAt = DtekDateTimeConverter.fromTimeDate(datum.startDate());
        final Instant predictedEndAt = DtekDateTimeConverter.fromTimeDate(datum.endDate());

        return new OutageBuilding(
                buildingNumber,
                new OutageDetail(
                        outageDescription,
                        startedAt,
                        predictedEndAt
                )
        );
    }

    private static String blankToNull(String value) {
        return isNotBlank(value) ? value.trim() : null;
    }

    private static boolean isNotBlank(String value) {
        return value != null
                && !value.isBlank();
    }
}
