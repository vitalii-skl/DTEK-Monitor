package dev.vitalii.dtekscraper.web.mapper;

import dev.vitalii.dtekscraper.core.model.StreetBuildings;
import dev.vitalii.dtekscraper.web.dto.response.StreetBuildingsResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StreetBuildingsWebMapperTest {

    private final StreetBuildingsWebMapper mapper = Mappers.getMapper(StreetBuildingsWebMapper.class);


    @Test
    void shouldMapStreetBuildingsToResponse() {
        final StreetBuildings domain = new StreetBuildings(
                "вул. Хрещатик",
                List.of("1", "2", "10", "10/2", "10А")
        );

        final StreetBuildingsResponse result = mapper.toResponse(domain);

        assertThat(result).isNotNull();
        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildingNumbers()).containsExactly("1", "2", "10", "10/2", "10А");
    }


    @Test
    void shouldMapStreetBuildingsWithEmptyBuildingNumbers() {
        final StreetBuildings domain = new StreetBuildings("вул. Хрещатик", List.of());

        final StreetBuildingsResponse result = mapper.toResponse(domain);

        assertThat(result).isNotNull();
        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildingNumbers()).isEmpty();
    }


    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }
}
