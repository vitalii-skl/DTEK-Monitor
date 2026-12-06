package dev.vitalii.dtekmonitor.core.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class DtekIntegrationException extends RuntimeException {

    private final HttpStatus status;


    protected DtekIntegrationException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
