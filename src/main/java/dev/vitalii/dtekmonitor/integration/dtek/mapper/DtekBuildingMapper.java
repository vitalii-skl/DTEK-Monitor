package dev.vitalii.dtekmonitor.integration.dtek.mapper;

import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import dev.vitalii.dtekmonitor.core.util.BuildingNumberComparator;
import dev.vitalii.dtekmonitor.integration.dtek.dto.HomeNumResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Map;

@Mapper
public interface DtekBuildingMapper {

    @Mapping(target = "buildings", source = "response", qualifiedByName = "extractBuildings")
    StreetBuildings toModel(String streetName, HomeNumResponse response);

    @Named("extractBuildings")
    default List<StreetBuildings.Building> extractBuildings(HomeNumResponse response) {
        if (response == null
                || Boolean.FALSE.equals(response.result())
                || response.data() == null) {
            return List.of();
        }

        return response.data().entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey(BuildingNumberComparator.INSTANCE))
                .map(DtekBuildingMapper::toBuilding)
                .toList();
    }

    private static StreetBuildings.Building toBuilding(Map.Entry<String, HomeNumResponse.Datum> entry) {
        final HomeNumResponse.Datum datum = entry.getValue();

        final List<String> groups = (datum != null && datum.subTypeReason() != null)
                ? List.copyOf(datum.subTypeReason())
                : List.of();

        return new StreetBuildings.Building(entry.getKey(), groups);
    }
}
