package dev.vitalii.dtekscraper.core.exception;

import lombok.Getter;

@Getter
public class DuplicateUserAddressException extends RuntimeException {

    private final Long streetId;
    private final String building;


    public DuplicateUserAddressException(Long streetId, String building) {
        super("UserAddress already exists");
        this.streetId = streetId;
        this.building = building;
    }

    public DuplicateUserAddressException(Long streetId, String building, Throwable e) {
        super("UserAddress already exists", e);
        this.streetId = streetId;
        this.building = building;
    }
}
