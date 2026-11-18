package dev.vitalii.dtekscraper.core.enums;

public enum PowerStatus {

    AVAILABLE,
    OUTAGE,
    POSSIBLE_OUTAGE,
    OUTAGE_FIRST_HALF,
    OUTAGE_SECOND_HALF,
    POSSIBLE_OUTAGE_FIRST_HALF,
    POSSIBLE_OUTAGE_SECOND_HALF,
    UNKNOWN,
    ;

    public static PowerStatus fromDtekValue(String dtekValue) {
        if (dtekValue == null) {
            return UNKNOWN;
        }

        return switch (dtekValue.trim().toLowerCase()) {
            case "yes" -> AVAILABLE;
            case "no" -> OUTAGE;
            case "maybe" -> POSSIBLE_OUTAGE;
            case "first" -> OUTAGE_FIRST_HALF;
            case "second" -> OUTAGE_SECOND_HALF;
            case "mfirst" -> POSSIBLE_OUTAGE_FIRST_HALF;
            case "msecond" -> POSSIBLE_OUTAGE_SECOND_HALF;
            default -> UNKNOWN;
        };
    }
}
