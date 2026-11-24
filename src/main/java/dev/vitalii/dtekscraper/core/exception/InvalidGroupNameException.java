package dev.vitalii.dtekscraper.core.exception;

public class InvalidGroupNameException extends RuntimeException {

    public InvalidGroupNameException(String groupName) {
        super("Invalid outage group name: '%s'".formatted(groupName));
    }
}
