package dev.vitalii.dtekscraper.core.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class InvalidGroupNameException extends RuntimeException {

    private final String requestedGroup;
    private final List<String> availableGroups;


    public InvalidGroupNameException(String requestedGroup, List<String> availableGroups) {
        super("Invalid outage group name: '%s'".formatted(requestedGroup));
        this.requestedGroup = requestedGroup;
        this.availableGroups = availableGroups;
    }
}
