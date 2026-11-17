package dev.vitalii.dtekscraper.core.util;

import lombok.experimental.UtilityClass;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@UtilityClass
public class DtekDateTimeConverter {

    private static final DateTimeFormatter DTEK_FORMATTER = DateTimeFormatter
            .ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.of("Europe/Kyiv"));


    public static Instant toInstant(String dtekTimeString) {
        if (dtekTimeString == null || dtekTimeString.isBlank()) {
            return null;
        }
        return DTEK_FORMATTER.parse(dtekTimeString, Instant::from);
    }

    public static String toDtekString(Instant instant) {
        if (instant == null) {
            return null;
        }
        return DTEK_FORMATTER.format(instant);
    }
}
