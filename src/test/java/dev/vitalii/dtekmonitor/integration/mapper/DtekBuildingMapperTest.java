package dev.vitalii.dtekmonitor.integration.mapper;

import dev.vitalii.dtekmonitor.core.model.StreetBuildings;
import dev.vitalii.dtekmonitor.integration.dtek.dto.HomeNumResponse;
import dev.vitalii.dtekmonitor.integration.dtek.mapper.DtekBuildingMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DtekBuildingMapperTest {

    private final DtekBuildingMapper mapper = Mappers.getMapper(DtekBuildingMapper.class);

    private static final HomeNumResponse.Datum EMPTY_DATUM =
            new HomeNumResponse.Datum(null, null, null, null, null, null, null);

    private HomeNumResponse.Datum datumWithGroups(List<String> groups) {
        return new HomeNumResponse.Datum(null, null, null, null, groups, null, null);
    }

    private static HomeNumResponse responseWithData(Map<String, HomeNumResponse.Datum> data) {
        return new HomeNumResponse(
                true, null, null, null, null, null, null, null, data, null, null
        );
    }

    @Test
    void shouldExtractGroupsAndSortBuildings() {
        final Map<String, HomeNumResponse.Datum> data = new HashMap<>();
        data.put("10Б", datumWithGroups(List.of("GVP2.1")));
        data.put("2", datumWithGroups(List.of("GVP1.1", "GVP1.2")));
        data.put("10/2", EMPTY_DATUM);
        data.put("10А", null);
        data.put("10", datumWithGroups(List.of("GVP3.1")));

        final HomeNumResponse response = responseWithData(data);

        final StreetBuildings result = mapper.toModel("вул. Хрещатик", response);

        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildings()).containsExactly(
                new StreetBuildings.Building("2", List.of("GVP1.1", "GVP1.2")),
                new StreetBuildings.Building("10", List.of("GVP3.1")),
                new StreetBuildings.Building("10/2", List.of()),
                new StreetBuildings.Building("10А", List.of()),
                new StreetBuildings.Building("10Б", List.of("GVP2.1"))
        );
    }

    @Test
    void shouldReturnNullBuildingsWhenResponseIsNull() {
        final StreetBuildings result = mapper.toModel("вул. Хрещатик", null);

        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildings()).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenResultIsFalse() {
        final Map<String, HomeNumResponse.Datum> data = Map.of("10", datumWithGroups(List.of("GVP1.1")));
        final HomeNumResponse response = new HomeNumResponse(
                false, null, null, null, null, null, null, null, data, null, null
        );

        final StreetBuildings result = mapper.toModel("вул. Хрещатик", response);

        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildings()).isEmpty();
    }


    @Test
    void shouldReturnEmptyListWhenDataIsNull() {
        final HomeNumResponse response = new HomeNumResponse(
                true, null, null, null, null, null, null, null, null, null, null
        );

        final StreetBuildings result = mapper.toModel("вул. Хрещатик", response);

        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildings()).isEmpty();
    }


    @Test
    void shouldReturnNullWhenAllInputsAreNull() {
        assertThat(mapper.toModel(null, null)).isNull();
    }
}
