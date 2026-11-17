package dev.vitalii.dtekscraper.core.enums;

public enum PowerStatus {

    AVAILABLE,
    OUTAGE,
    POSSIBLE_OUTAGE,
    AVAILABLE_FIRST_HALF,
    AVAILABLE_SECOND_HALF,
    POSSIBLE_AVAILABLE_FIRST_HALF,
    POSSIBLE_AVAILABLE_SECOND_HALF,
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
            case "first" -> AVAILABLE_FIRST_HALF;
            case "second" -> AVAILABLE_SECOND_HALF;
            case "mfirst" -> POSSIBLE_AVAILABLE_FIRST_HALF;
            case "msecond" -> POSSIBLE_AVAILABLE_SECOND_HALF;
            default -> UNKNOWN;
        };
    }
}
