package dev.vitalii.dtekmonitor.core.exception;

import java.io.Serializable;

public class UserAddressNotFoundException extends NotFoundException {

    public UserAddressNotFoundException(Serializable userAddressId) {
        super("UserAddress", "ID", userAddressId);
    }
}
