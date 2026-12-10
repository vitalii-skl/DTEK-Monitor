package dev.vitalii.dtekmonitor.core.exception;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SqlStates {

    public static final String UNIQUE_VIOLATION = "23505";
    public static final String FOREIGN_KEY_VIOLATION = "23503";
}
