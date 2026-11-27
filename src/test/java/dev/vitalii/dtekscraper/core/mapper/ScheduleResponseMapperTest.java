package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;
import dev.vitalii.dtekscraper.core.model.Day;
import dev.vitalii.dtekscraper.core.model.Schedule;
import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleResponseMapperTest {

    private final ScheduleResponseMapper mapper = Mappers.getMapper(ScheduleResponseMapper.class);

    @Test
    @DisplayName("Should successfully map Schedule domain model to ScheduleResponse DTO")
    void shouldMapScheduleToResponse() {
        // Given
        final Instant publishedAt = Instant.parse("2026-11-27T22:00:00Z");
        final LocalDate date = LocalDate.of(2026, 11, 27);
        final Map<String, PowerStatus> powerMap = Map.of(
                "00:00", PowerStatus.AVAILABLE,
                "01:00", PowerStatus.OUTAGE
        );

        // Uses your domain Day and Day.Group
        final Day.Group domainGroup = new Day.Group("GPV1.1", powerMap);
        final Day domainDay = new Day(date, List.of(domainGroup));
        final Schedule schedule = new Schedule(publishedAt, List.of(domainDay));

        // When
        final ScheduleResponse response = mapper.toResponse(schedule);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.publishedAt()).isEqualTo(publishedAt);
        assertThat(response.days()).hasSize(1);

        final ScheduleResponse.Day dayDto = response.days().getFirst();
        assertThat(dayDto.date()).isEqualTo(date);
        assertThat(dayDto.groups()).hasSize(1);

        final ScheduleResponse.Group groupDto = dayDto.groups().getFirst();
        assertThat(groupDto.name()).isEqualTo("GPV1.1");
        assertThat(groupDto.hours()).containsExactlyInAnyOrderEntriesOf(powerMap);
    }

    @Test
    @DisplayName("Should return null when input schedule is null")
    void shouldReturnNullWhenScheduleIsNull() {
        // When
        final ScheduleResponse response = mapper.toResponse(null);

        // Then
        assertThat(response).isNull();
    }

    @Test
    @DisplayName("Should properly map Schedule when days list is empty")
    void shouldMapScheduleWithEmptyDays() {
        // Given
        final Instant publishedAt = Instant.parse("2026-11-27T22:00:00Z");
        final Schedule schedule = new Schedule(publishedAt, List.of());

        // When
        final ScheduleResponse response = mapper.toResponse(schedule);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.publishedAt()).isEqualTo(publishedAt);
        assertThat(response.days()).isEmpty();
    }
}
