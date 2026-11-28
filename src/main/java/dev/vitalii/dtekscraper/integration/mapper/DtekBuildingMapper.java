package dev.vitalii.dtekscraper.integration.mapper;

import dev.vitalii.dtekscraper.core.model.StreetBuildings;
import dev.vitalii.dtekscraper.core.util.BuildingNumberComparator;
import dev.vitalii.dtekscraper.integration.dto.HomeNumResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Objects;

@Mapper
public interface DtekBuildingMapper {

    @Mapping(target = "streetName", source = "streetName")
    @Mapping(
            target = "buildingNumbers",
            source = "response",
            qualifiedByName = "extractBuildingNumbers",
            defaultExpression = "java(java.util.List.of())"
    )
    StreetBuildings toModel(String streetName, HomeNumResponse response);

    @Named("extractBuildingNumbers")
    default List<String> extractBuildingNumbers(HomeNumResponse response) {
        if (response == null
                || Boolean.FALSE.equals(response.result())
                || response.data() == null) {
            return List.of();
        }
        return response.data()
                .keySet()
                .stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(number -> !number.isBlank())
                .distinct()
                .sorted(BuildingNumberComparator.INSTANCE)
                .toList();
    }
}
