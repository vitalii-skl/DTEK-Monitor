package dev.vitalii.dtekscraper.core.exception;

public class StreetNotFoundException extends RuntimeException {

    public StreetNotFoundException(Long id) {
        super("Street with id: " + id + " not found.");
    }
}
