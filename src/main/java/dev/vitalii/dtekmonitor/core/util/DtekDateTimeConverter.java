package dev.vitalii.dtekmonitor.core.util;

import lombok.experimental.UtilityClass;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

@UtilityClass
public class DtekDateTimeConverter {

    private static final DateTimeFormatter DTEK_DATE_TIME_FORMATTER = DateTimeFormatter
            .ofPattern("dd.MM.yyyy HH:mm")
            .withZone(DtekConstants.KYIV_ZONE);


    public static Instant fromDateTime(String dtekDateTime) {
        if (dtekDateTime == null || dtekDateTime.isBlank()) {
            return null;
        }
        return DTEK_DATE_TIME_FORMATTER.parse(dtekDateTime, Instant::from);
    }

    public static String toDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return DTEK_DATE_TIME_FORMATTER.format(instant);
    }
}
