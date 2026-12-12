package dev.vitalii.dtekmonitor.integration.mapper;

import dev.vitalii.dtekmonitor.core.enums.PowerStatus;
import dev.vitalii.dtekmonitor.core.model.Day;
import dev.vitalii.dtekmonitor.core.model.Schedule;
import dev.vitalii.dtekmonitor.core.util.DtekConstants;
import dev.vitalii.dtekmonitor.core.util.DtekDateTimeConverter;
import dev.vitalii.dtekmonitor.integration.dtek.dto.CheckDisconUpdateResponse;
import dev.vitalii.dtekmonitor.integration.dtek.mapper.DtekScheduleMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

class DtekScheduleMapperTest {

    private final DtekScheduleMapper mapper = Mappers.getMapper(DtekScheduleMapper.class);


    @Test
    @DisplayName("Should successfully map valid CheckDisconUpdateResponse to Schedule domain model")
    void shouldMapValidPayloadToSchedule() {
        // Given
        // 24 hours of sample raw values from DTEK ("yes", "no", "first", etc.)
        final Map<String, String> hoursMap = new HashMap<>();
        for (int i = 1; i <= 24; i++) {
            hoursMap.put(String.valueOf(i), i % 2 == 0 ? "yes" : "no");
        }

        // 1732665600 -> 2024-11-27 00:00:00 Europe/Kyiv
        // 1732752000 -> 2024-11-28 00:00:00 Europe/Kyiv
        final String dayOneTimestamp = "1732665600";
        final String dayTwoTimestamp = "1732752000";

        // Insert dayTwo before dayOne to verify sorting by date
        final Map<String, Map<String, Map<String, String>>> rawData = new HashMap<>();
        rawData.put(dayTwoTimestamp, Map.of(
                "GPV2.1", hoursMap
        ));
        // Insert groups in unsorted order to verify GroupScheduleComparator
        rawData.put(dayOneTimestamp, Map.of(
                "GPV2.1", hoursMap,
                "GPV1.1", hoursMap
        ));

        final String updateTimestamp = "27.11.2024 22:30";
        final CheckDisconUpdateResponse response = new CheckDisconUpdateResponse(
                true,
                new CheckDisconUpdateResponse.Fact(rawData, updateTimestamp, 1),
                null,
                true,
                true
        );

        // When
        final Schedule result = mapper.toModel(response);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.publishedAt()).isNotNull();
        final Instant expectedPublishedAt = DtekDateTimeConverter.fromDateTime(updateTimestamp);
        assertThat(result.publishedAt()).isEqualTo(expectedPublishedAt);

        // 1. Verify Days are sorted chronologically
        assertThat(result.days()).hasSize(2);
        final Day firstDay = result.days().get(0);
        final Day secondDay = result.days().get(1);

        final LocalDate expectedFirstDate = Instant.ofEpochSecond(Long.parseLong(dayOneTimestamp))
                .atZone(DtekConstants.KYIV_ZONE)
                .toLocalDate();
        final LocalDate expectedSecondDate = Instant.ofEpochSecond(Long.parseLong(dayTwoTimestamp))
                .atZone(DtekConstants.KYIV_ZONE)
                .toLocalDate();

        assertThat(firstDay.date()).isEqualTo(expectedFirstDate);
        assertThat(secondDay.date()).isEqualTo(expectedSecondDate);

        // 2. Verify Groups inside Day are sorted using GroupScheduleComparator
        assertThat(firstDay.groups()).hasSize(2);
        assertThat(firstDay.groups().get(0).name()).isEqualTo("GPV1.1");
        assertThat(firstDay.groups().get(1).name()).isEqualTo("GPV2.1");

        // 3. Verify exactly 24 hour slots formatted as HH:00
        final Day.Group firstGroup = firstDay.groups().get(0);
        assertThat(firstGroup.hours()).hasSize(24);
        assertThat(firstGroup.hours()).contains(
                entry("00:00", PowerStatus.fromDtekValue(hoursMap.get("1"))),
                entry("01:00", PowerStatus.fromDtekValue(hoursMap.get("2"))),
                entry("23:00", PowerStatus.fromDtekValue(hoursMap.get("24")))
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should return empty Schedule when response is null")
    void shouldReturnEmptyScheduleWhenResponseIsNull(CheckDisconUpdateResponse response) {
        // When
        final Schedule result = mapper.toModel(response);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.publishedAt()).isNull();
        assertThat(result.days()).isEmpty();
    }

    @Test
    @DisplayName("Should return empty Schedule when result flag is false")
    void shouldReturnEmptyScheduleWhenResultIsFalse() {
        // Given
        final CheckDisconUpdateResponse response = new CheckDisconUpdateResponse(
                false,
                new CheckDisconUpdateResponse.Fact(Map.of(), "27.11.2024 22:00", 1),
                null,
                false,
                false
        );

        // When
        final Schedule result = mapper.toModel(response);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.publishedAt()).isNull();
        assertThat(result.days()).isEmpty();
    }

    @Test
    @DisplayName("Should return empty Schedule when fact is null")
    void shouldReturnEmptyScheduleWhenFactIsNull() {
        // Given
        final CheckDisconUpdateResponse response = new CheckDisconUpdateResponse(
                true,
                null,
                null,
                false,
                false
        );

        // When
        final Schedule result = mapper.toModel(response);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.publishedAt()).isNull();
        assertThat(result.days()).isEmpty();
    }

    @Test
    @DisplayName("Should preserve publishedAt and return empty days when fact data is null")
    void shouldPreservePublishedAtWhenFactDataIsNull() {
        // Given
        final String updateTime = "27.11.2024 22:45";
        final CheckDisconUpdateResponse response = new CheckDisconUpdateResponse(
                true,
                new CheckDisconUpdateResponse.Fact(null, updateTime, 1),
                null,
                false,
                false
        );

        // When
        final Schedule result = mapper.toModel(response);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.publishedAt()).isNotNull();
        assertThat(result.days()).isEmpty();
    }
}
