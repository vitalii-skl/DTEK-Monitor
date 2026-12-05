package dev.vitalii.dtekscraper.core.exception;

import org.springframework.http.HttpStatus;

public class DtekAddressNotExistException extends DtekIntegrationException {

    public DtekAddressNotExistException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
