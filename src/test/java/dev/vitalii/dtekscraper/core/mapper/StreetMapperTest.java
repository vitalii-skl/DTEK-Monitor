package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.entity.Street;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

class StreetMapperTest {

    private final StreetMapper mapper = Mappers.getMapper(StreetMapper.class);


    @Test
    void toEntity_mapsNameAndLeavesIgnoredFieldsNull() {
        String streetName = "вул. Хрещатик";

        Street result = mapper.toEntity(streetName);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(streetName);
        assertThat(result.getId()).isNull();
        assertThat(result.getDeactivatedAt()).isNull();
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void toEntity_returnsNullWhenNameIsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }
}
