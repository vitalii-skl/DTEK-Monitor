package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;
import dev.vitalii.dtekscraper.core.model.Day;
import dev.vitalii.dtekscraper.core.model.Day.Group;
import dev.vitalii.dtekscraper.web.dto.response.ScheduleResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleSnapshotMapperTest {

    private final ScheduleSnapshotMapper mapper = Mappers.getMapper(ScheduleSnapshotMapper.class);


    @Test
    void toDailySchedules_mapsNestedRecordsCorrectly() {
        final LocalDate date = LocalDate.of(2026, 11, 22);
        final Map<String, PowerStatus> hours = Map.of(
                "00:00", PowerStatus.AVAILABLE,
                "01:00", PowerStatus.OUTAGE
        );

        final List<ScheduleResponse.Day> response = List.of(
                new ScheduleResponse.Day(date, List.of(new ScheduleResponse.Group("GPV1.1", hours))),
                new ScheduleResponse.Day(date, List.of(new ScheduleResponse.Group("GPV2.1", hours)))
        );

        final List<Day> model = mapper.toModels(response);

        assertThat(model)
                .containsExactly(
                        new Day(date, List.of(new Group("GPV1.1", hours))),
                        new Day(date, List.of(new Group("GPV2.1", hours)))
                );
    }

    @Test
    void toDailyScheduleDtos_mapsNestedRecordsCorrectly() {
        final LocalDate date = LocalDate.of(2026, 11, 22);
        final Map<String, PowerStatus> hours = Map.of(
                "00:00", PowerStatus.AVAILABLE,
                "01:00", PowerStatus.OUTAGE
        );

        final List<Day> model = List.of(
                new Day(date, List.of(new Group("GPV1.1", hours))),
                new Day(date, List.of(new Group("GPV2.1", hours)))
        );

        final List<ScheduleResponse.Day> response = mapper.toResponse(model);

        assertThat(response)
                .containsExactly(
                        new ScheduleResponse.Day(date, List.of(new ScheduleResponse.Group("GPV1.1", hours))),
                        new ScheduleResponse.Day(date, List.of(new ScheduleResponse.Group("GPV2.1", hours)))
                );
    }

    @Test
    void returnsNullWhenInputIsNull() {
        assertThat(mapper.toModels(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void returnsEmptyListWhenInputIsEmpty() {
        assertThat(mapper.toModels(List.of())).isEmpty();
        assertThat(mapper.toResponse(List.of())).isEmpty();
    }
}
