package dev.vitalii.dtekmonitor.integration.dtek.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class DtekException extends RuntimeException {

    private final HttpStatus httpStatus;


    public DtekException(int statusCode, String message) {
        super(message);

        final HttpStatus resolved = HttpStatus.resolve(statusCode);

        this.httpStatus = resolved != null ? resolved : HttpStatus.BAD_GATEWAY;
    }

    public DtekException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = HttpStatus.SERVICE_UNAVAILABLE;
    }

    public DtekException(HttpStatus status, String message) {
        super(message);
        this.httpStatus = status;
    }
}
