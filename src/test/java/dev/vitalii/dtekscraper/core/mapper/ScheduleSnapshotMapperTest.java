package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.entity.ScheduleSnapshot;
import dev.vitalii.dtekscraper.core.model.Day;
import dev.vitalii.dtekscraper.core.model.Schedule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleSnapshotMapperTest {

    private final ScheduleSnapshotMapper mapper = Mappers.getMapper(ScheduleSnapshotMapper.class);


    @Test
    @DisplayName("Should correctly map ScheduleSnapshot entity to Schedule domain model")
    void shouldMapSnapshotToSchedule() {
        // Given
        final Instant publishedAt = Instant.parse("2026-11-27T12:00:00Z");
        final Day day = new Day(LocalDate.of(2026, 11, 27), List.of());
        final List<Day> days = List.of(day);

        final ScheduleSnapshot snapshot = new ScheduleSnapshot(
                1L,
                Instant.now(),
                publishedAt,
                days
        );

        // When
        final Schedule result = mapper.toModel(snapshot);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.publishedAt()).isEqualTo(publishedAt);
        assertThat(result.days()).containsExactlyElementsOf(days);
    }

    @Test
    @DisplayName("Should return null when input snapshot is null")
    void shouldReturnNullWhenSnapshotIsNull() {
        // When
        final Schedule result = mapper.toModel(null);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should handle empty days list properly")
    void shouldHandleEmptyDays() {
        // Given
        final Instant publishedAt = Instant.parse("2026-11-27T10:00:00Z");
        final ScheduleSnapshot snapshot = new ScheduleSnapshot(publishedAt, List.of());

        // When
        final Schedule result = mapper.toModel(snapshot);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.publishedAt()).isEqualTo(publishedAt);
        assertThat(result.days()).isEmpty();
    }
}
