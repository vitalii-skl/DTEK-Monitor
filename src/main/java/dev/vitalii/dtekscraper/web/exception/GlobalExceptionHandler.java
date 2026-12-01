package dev.vitalii.dtekscraper.web.exception;

import dev.vitalii.dtekscraper.core.exception.InvalidGroupNameException;
import dev.vitalii.dtekscraper.core.exception.NotFoundException;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.core.JacksonException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Log4j2
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        final Map<String, String> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null
                                ? fieldError.getDefaultMessage()
                                : "Invalid value",
                        (existing, _) -> existing, // keeps first message if multiple errors on same field
                        LinkedHashMap::new
                ));

        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .detail("The request contains invalid parameters")
                .title("Validation Failed")
                .addProperty("invalidParams", errors)
                .build();
    }

    @ExceptionHandler(JacksonException.class)
    public ProblemDetail handleJacksonException(JacksonException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_GATEWAY)
                .detail("Failed to parse data from the external provider.")
                .title("Upstream Integration Error")
                .build();
    }

    @ExceptionHandler(InvalidGroupNameException.class)
    public ProblemDetail handleInvalidGroupNameException(InvalidGroupNameException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.BAD_REQUEST)
                .detail(e.getMessage())
                .title("Invalid Outage Group")
                .addProperty("requestedGroup", e.getRequestedGroup())
                .addProperty("availableGroups", e.getAvailableGroups())
                .build();
    }

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFoundException(NotFoundException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.NOT_FOUND)
                .detail(e.getMessage())
                .title(e.getResourceName() + " Not Found")
                .build();
    }

    @ExceptionHandler(DuplicateUserEmailException.class)
    public ProblemDetail handleDuplicateUserEmailException(DuplicateUserEmailException e) {
        return ProblemDetailBuilder.forStatus(HttpStatus.CONFLICT)
                .detail(e.getMessage())
                .title("Duplicate User Email")
                .addProperty("email", e.getEmail())
                .build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDeniedException(AccessDeniedException e) {
        throw e;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(AuthenticationException e) {
        log.warn("Authentication failed: {}", e.getMessage());

        return ProblemDetailBuilder.forStatus(HttpStatus.UNAUTHORIZED)
                .title("Unauthorized")
                .detail("Invalid email or password")
                .build();
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception e) {
        log.error("Unhandled exception", e);

        return ProblemDetailBuilder.forStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .title("Internal Server Error")
                .detail("An unexpected error occurred")
                .build();
    }
}
