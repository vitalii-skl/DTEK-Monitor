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
                List.of(
                        new StreetBuildings.Building("1", List.of("GPV1.1")),
                        new StreetBuildings.Building("2", List.of("GPV1.1", "GPV1.2")),
                        new StreetBuildings.Building("10", List.of())
                )
        );

        final StreetBuildingsResponse result = mapper.toResponse(domain);

        assertThat(result).isNotNull();
        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildings()).containsExactly(
                new StreetBuildingsResponse.Building("1", List.of("GPV1.1")),
                new StreetBuildingsResponse.Building("2", List.of("GPV1.1", "GPV1.2")),
                new StreetBuildingsResponse.Building("10", List.of())
        );
    }


    @Test
    void shouldMapStreetBuildingsWithEmptyBuildingNumbers() {
        final StreetBuildings domain = new StreetBuildings("вул. Хрещатик", List.of());

        final StreetBuildingsResponse result = mapper.toResponse(domain);

        assertThat(result).isNotNull();
        assertThat(result.streetName()).isEqualTo("вул. Хрещатик");
        assertThat(result.buildings()).isEmpty();
    }


    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }
}
