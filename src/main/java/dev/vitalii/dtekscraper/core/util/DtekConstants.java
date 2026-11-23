package dev.vitalii.dtekscraper.core.util;

import lombok.experimental.UtilityClass;

import java.time.ZoneId;

@UtilityClass
public class DtekConstants {

    public static final String KYIV_ZONE_ID_STRING = "Europe/Kyiv";
    public static final ZoneId KYIV_ZONE = ZoneId.of(KYIV_ZONE_ID_STRING);
}
