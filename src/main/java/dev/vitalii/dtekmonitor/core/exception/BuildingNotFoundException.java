package dev.vitalii.dtekmonitor.core.exception;

public class BuildingNotFoundException extends NotFoundException {

    public BuildingNotFoundException(String buildingNumber) {
        super("Building", "Number", buildingNumber);
    }
}
