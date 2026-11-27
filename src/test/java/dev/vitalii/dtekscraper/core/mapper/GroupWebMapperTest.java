package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.model.OutageGroup;
import dev.vitalii.dtekscraper.web.dto.response.GroupResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GroupWebMapperTest {

    private final GroupWebMapper mapper = Mappers.getMapper(GroupWebMapper.class);


    @Test
    @DisplayName("Should successfully map list of OutageGroup models to list of GroupResponse DTOs")
    void shouldMapOutageGroupsToGroupResponses() {
        // Given
        final List<OutageGroup> groups = List.of(
                new OutageGroup("GPV1.1"),
                new OutageGroup("GPV1.2"),
                new OutageGroup("GPV2.1")
        );

        // When
        final List<GroupResponse> result = mapper.toResponses(groups);

        // Then
        assertThat(result)
                .isNotNull()
                .hasSize(3)
                .extracting(GroupResponse::name)
                .containsExactly("GPV1.1", "GPV1.2", "GPV2.1");
    }

    @Test
    @DisplayName("Should return null when input list is null")
    void shouldReturnNullWhenInputListIsNull() {
        // When
        final List<GroupResponse> result = mapper.toResponses(null);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should return empty list when input list is empty")
    void shouldReturnEmptyListWhenInputListIsEmpty() {
        // When
        final List<GroupResponse> result = mapper.toResponses(List.of());

        // Then
        assertThat(result).isNotNull().isEmpty();
    }
}
