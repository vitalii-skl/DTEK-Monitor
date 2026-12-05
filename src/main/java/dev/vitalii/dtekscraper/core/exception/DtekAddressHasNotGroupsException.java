package dev.vitalii.dtekscraper.core.exception;

import org.springframework.http.HttpStatus;

public class DtekAddressHasNotGroupsException extends DtekIntegrationException {

    public DtekAddressHasNotGroupsException(String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, message);
    }
}
