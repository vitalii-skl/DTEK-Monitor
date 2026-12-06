package dev.vitalii.dtekmonitor.core.exception;

public class StreetNotFoundException extends NotFoundException {

    public StreetNotFoundException(Long streetId) {
        super("Street", "ID", streetId);
    }
}
