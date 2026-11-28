package dev.vitalii.dtekscraper.integration.mapper;

import dev.vitalii.dtekscraper.core.model.StreetBuildings;
import dev.vitalii.dtekscraper.integration.dto.HomeNumResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DtekBuildingMapperTest {

    private final DtekBuildingMapper mapper = Mappers.getMapper(DtekBuildingMapper.class);

    private static final HomeNumResponse.Datum EMPTY_DATUM =
            new HomeNumResponse.Datum(null, null, null, null, null, null, null);


    private static HomeNumResponse responseWithData(Map<String, HomeNumResponse.Datum> data) {
        return new HomeNumResponse(
                true, null, null, null, null, null, null, null, data, null, null
        );
    }

    @Test
    void shouldExtractTrimAndSortBuildingNumbers() {
        final Map<String, HomeNumResponse.Datum> data = new HashMap<>();
        data.put("10Б", EMPTY_DATUM);
        data.put(" 2 ", EMPTY_DATUM);
        data.put("10/2", EMPTY_DATUM);
        data.put("10А", EMPTY_DATUM);
        data.put("10", EMPTY_DATUM);
        data.put(" 10 ", EMPTY_DATUM);
        data.put("   ", EMPTY_DATUM);
        data.put(null, EMPTY_DATUM);

        final HomeNumResponse response = responseWithData(data);

        final StreetBuildings result = mapper.toModel("вул. Хрещатик", response);

        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildingNumbers())
                .containsExactly("2", "10", "10/2", "10А", "10Б");
    }


    @Test
    void shouldReturnEmptyListWhenResponseIsNull() {
        final StreetBuildings result = mapper.toModel("вул. Хрещатик", null);

        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildingNumbers()).isEmpty();
    }


    @Test
    void shouldReturnEmptyListWhenDataIsNull() {
        final HomeNumResponse response = new HomeNumResponse(null, null, null, null, null, null, null, null, null, null, null);

        final StreetBuildings result = mapper.toModel("вул. Хрещатик", response);

        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildingNumbers()).isEmpty();
    }


    @Test
    void shouldReturnNullWhenAllInputsAreNull() {
        assertThat(mapper.toModel(null, null)).isNull();
    }
}
