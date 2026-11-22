package dev.vitalii.dtekscraper.core.mapper;

import dev.vitalii.dtekscraper.core.enums.PowerStatus;
import dev.vitalii.dtekscraper.core.model.DailySchedule;
import dev.vitalii.dtekscraper.core.model.DailySchedule.GroupSchedule;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse.DailyScheduleDto;
import dev.vitalii.dtekscraper.web.dto.response.OutageScheduleResponse.GroupScheduleDto;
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
        final Map<String, PowerStatus> schedule = Map.of(
                "00:00", PowerStatus.AVAILABLE,
                "01:00", PowerStatus.OUTAGE
        );

        final List<DailyScheduleDto> input = List.of(
                new DailyScheduleDto(date, List.of(new GroupScheduleDto("GPV1.1", schedule))),
                new DailyScheduleDto(date, List.of(new GroupScheduleDto("GPV2.1", schedule)))
        );

        final List<DailySchedule> result = mapper.toDailySchedules(input);

        assertThat(result)
                .containsExactly(
                        new DailySchedule(date, List.of(new GroupSchedule("GPV1.1", schedule))),
                        new DailySchedule(date, List.of(new GroupSchedule("GPV2.1", schedule)))
                );
    }

    @Test
    void toDailyScheduleDtos_mapsNestedRecordsCorrectly() {
        final LocalDate date = LocalDate.of(2026, 11, 22);
        final Map<String, PowerStatus> schedule = Map.of(
                "00:00", PowerStatus.AVAILABLE,
                "01:00", PowerStatus.OUTAGE
        );

        final List<DailySchedule> input = List.of(
                new DailySchedule(date, List.of(new GroupSchedule("GPV1.1", schedule))),
                new DailySchedule(date, List.of(new GroupSchedule("GPV2.1", schedule)))
        );

        final List<DailyScheduleDto> result = mapper.toDailyScheduleDtos(input);

        assertThat(result)
                .containsExactly(
                        new DailyScheduleDto(date, List.of(new GroupScheduleDto("GPV1.1", schedule))),
                        new DailyScheduleDto(date, List.of(new GroupScheduleDto("GPV2.1", schedule)))
                );
    }

    @Test
    void returnsNullWhenInputIsNull() {
        assertThat(mapper.toDailySchedules(null)).isNull();
        assertThat(mapper.toDailyScheduleDtos(null)).isNull();
    }

    @Test
    void returnsEmptyListWhenInputIsEmpty() {
        assertThat(mapper.toDailySchedules(List.of())).isEmpty();
        assertThat(mapper.toDailyScheduleDtos(List.of())).isEmpty();
    }
}
