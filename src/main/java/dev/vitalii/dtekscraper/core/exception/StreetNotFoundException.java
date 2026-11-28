package dev.vitalii.dtekscraper.core.exception;

public class StreetNotFoundException extends NotFoundException {

    public StreetNotFoundException(Long streetId) {
        super("Street", "ID", streetId);
    }
}
